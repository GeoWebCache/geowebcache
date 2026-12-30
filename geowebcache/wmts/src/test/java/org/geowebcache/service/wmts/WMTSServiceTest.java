package org.geowebcache.service.wmts;

import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.arrayContaining;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.equalToIgnoringCase;
import static org.hamcrest.Matchers.hasEntry;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.collections4.map.CaseInsensitiveMap;
import org.apache.commons.io.FileUtils;
import org.custommonkey.xmlunit.SimpleNamespaceContext;
import org.custommonkey.xmlunit.XMLUnit;
import org.custommonkey.xmlunit.XpathEngine;
import org.geowebcache.GeoWebCacheDispatcher;
import org.geowebcache.GeoWebCacheException;
import org.geowebcache.config.BaseConfiguration;
import org.geowebcache.config.ConfigurationResourceProvider;
import org.geowebcache.config.DefaultGridsets;
import org.geowebcache.config.GridSetConfiguration;
import org.geowebcache.config.XMLConfiguration;
import org.geowebcache.config.XMLFileResourceProvider;
import org.geowebcache.config.XMLGridSubset;
import org.geowebcache.config.legends.LegendInfo;
import org.geowebcache.config.legends.LegendInfoBuilder;
import org.geowebcache.config.meta.ServiceContact;
import org.geowebcache.config.meta.ServiceInformation;
import org.geowebcache.config.meta.ServiceProvider;
import org.geowebcache.conveyor.Conveyor;
import org.geowebcache.conveyor.Conveyor.RequestHandler;
import org.geowebcache.conveyor.ConveyorTile;
import org.geowebcache.filter.parameters.ParameterFilter;
import org.geowebcache.filter.parameters.StringParameterFilter;
import org.geowebcache.filter.security.SecurityDispatcher;
import org.geowebcache.grid.BoundingBox;
import org.geowebcache.grid.GridSet;
import org.geowebcache.grid.GridSetBroker;
import org.geowebcache.grid.GridSubset;
import org.geowebcache.grid.SRS;
import org.geowebcache.io.ByteArrayResource;
import org.geowebcache.io.XMLBuilder;
import org.geowebcache.layer.TileJSONProvider;
import org.geowebcache.layer.TileLayer;
import org.geowebcache.layer.TileLayerDispatcher;
import org.geowebcache.layer.meta.MetadataURL;
import org.geowebcache.layer.meta.TileJSON;
import org.geowebcache.layer.meta.VectorLayerMetadata;
import org.geowebcache.mime.ApplicationMime;
import org.geowebcache.mime.ImageMime;
import org.geowebcache.mime.MimeType;
import org.geowebcache.mime.XMLMime;
import org.geowebcache.service.OWSException;
import org.geowebcache.stats.RuntimeStats;
import org.geowebcache.storage.StorageBroker;
import org.geowebcache.util.NullURLMangler;
import org.geowebcache.util.URLMangler;
import org.geowebcache.util.URLs;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.mockito.Mockito;
import org.springframework.context.ApplicationContext;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.context.WebApplicationContext;
import org.w3c.dom.Document;

@SuppressWarnings("DirectInvocationOnMock")
public class WMTSServiceTest {

    private WMTSService service;

    private StorageBroker sb;

    private TileLayerDispatcher tld;

    private GridSetBroker gridsetBroker;

    @Rule
    public TemporaryFolder temp = new TemporaryFolder();

    private File configDir;
    private File configFile;

    @Before
    public void setUp() throws Exception {
        sb = mock(StorageBroker.class);
        tld = mock(TileLayerDispatcher.class);
        gridsetBroker = new GridSetBroker(Collections.singletonList(new DefaultGridsets(true, true)));
    }

    private TileLayerDispatcher mockTileLayerDispatcher() throws Exception {
        XMLConfiguration config2 = getConfig();
        ApplicationContext appContext = mock(ApplicationContext.class);
        final HashMap<String, GridSetConfiguration> beans = new HashMap<>(2);
        GridSetConfiguration defaultGridSets = new DefaultGridsets(true, true);
        beans.put("defaultGridSets", defaultGridSets);
        beans.put("xmlConfig", config2);
        when(appContext.getBeansOfType(GridSetConfiguration.class)).thenReturn(beans);
        when(appContext.getBean("defaultGridSets")).thenReturn(defaultGridSets);
        when(appContext.getBean("xmlConfig")).thenReturn(config2);
        when(appContext.getBean(BaseConfiguration.class)).thenReturn(config2);
        when(appContext.getBeansOfType(BaseConfiguration.class))
                .thenReturn(Collections.singletonMap("xmlConfig", config2));
        TileLayerDispatcher tldx = new TileLayerDispatcher(gridsetBroker, null);
        tldx.setApplicationContext(appContext);
        tldx.afterPropertiesSet();
        return tldx;
    }

    protected XMLConfiguration getConfig() throws Exception {
        if (configFile == null) {
            // create a temp XML config
            configDir = temp.getRoot();
            configFile = temp.newFile(XMLConfiguration.DEFAULT_CONFIGURATION_FILE_NAME);
            // copy the example XML to the temp config file
            URL source = this.getClass().getResource("geowebcache_190.xml");
            assertNotNull(source);
            FileUtils.copyURLToFile(source, configFile);
        }
        // initialize the config with an XMLFileResourceProvider that uses the temp
        // config file
        gridsetBroker = new GridSetBroker(Collections.singletonList(new DefaultGridsets(true, true)));
        ConfigurationResourceProvider configProvider = new XMLFileResourceProvider(
                XMLConfiguration.DEFAULT_CONFIGURATION_FILE_NAME,
                (WebApplicationContext) null,
                configDir.getAbsolutePath(),
                null);
        XMLConfiguration config = new XMLConfiguration(null, configProvider);
        config.setGridSetBroker(gridsetBroker);
        config.afterPropertiesSet();
        return config;
    }

    private TileLayer mockTileLayer(String layerName, List<String> gridSetNames, List<ParameterFilter> parameterFilters)
            throws Exception {
        return mockTileLayer(layerName, gridSetNames, parameterFilters, true);
    }

    private TileLayer mockTileLayer(
            String layerName, List<String> gridSetNames, List<ParameterFilter> parameterFilters, boolean advertised)
            throws Exception {

        TileLayer tileLayer = mock(TileLayer.class);
        when(tld.getTileLayer(eq(layerName))).thenReturn(tileLayer);
        when(tileLayer.getName()).thenReturn(layerName);
        when(tileLayer.isEnabled()).thenReturn(true);
        when(tileLayer.isAdvertised()).thenReturn(advertised);

        final MimeType mimeType1 = MimeType.createFromFormat("image/png");
        final MimeType mimeType2 = MimeType.createFromFormat("image/jpeg");
        when(tileLayer.getMimeTypes()).thenReturn(Arrays.asList(mimeType1, mimeType2));

        final MimeType infoMimeType1 = MimeType.createFromFormat("text/plain");
        final MimeType infoMimeType2 = MimeType.createFromFormat("text/html");
        final MimeType infoMimeType3 = MimeType.createFromFormat("application/vnd.ogc.gml");
        when(tileLayer.getInfoMimeTypes()).thenReturn(Arrays.asList(infoMimeType1, infoMimeType2, infoMimeType3));

        Map<String, GridSubset> subsets = new HashMap<>();
        Map<SRS, List<GridSubset>> bySrs = new HashMap<>();

        GridSetBroker broker = gridsetBroker;

        for (String gsetName : gridSetNames) {
            GridSet gridSet = broker.get(gsetName);
            XMLGridSubset xmlGridSubset = new XMLGridSubset();
            String gridSetName = gridSet.getName();
            xmlGridSubset.setGridSetName(gridSetName);
            GridSubset gridSubSet = xmlGridSubset.getGridSubSet(broker);
            subsets.put(gsetName, gridSubSet);

            List<GridSubset> list = bySrs.get(gridSet.getSrs());
            if (list == null) {
                list = new ArrayList<>();
                bySrs.put(gridSet.getSrs(), list);
            }
            list.add(gridSubSet);

            when(tileLayer.getGridSubset(eq(gsetName))).thenReturn(gridSubSet);
        }

        for (SRS srs : bySrs.keySet()) {
            List<GridSubset> list = bySrs.get(srs);
            when(tileLayer.getGridSubsetsForSRS(eq(srs))).thenReturn(list);
        }
        when(tileLayer.getGridSubsets()).thenReturn(subsets.keySet());

        when(tileLayer.getParameterFilters()).thenReturn(parameterFilters);

        // sanity check
        for (String gsetName : gridSetNames) {
            assertTrue(tileLayer.getGridSubsets().contains(gsetName));
            assertNotNull(tileLayer.getGridSubset(gsetName));
        }

        return tileLayer;
    }

    private TileLayer mockTileLayerWithJSONSupport(String layerName, List<String> gridSetNames) throws Exception {

        TileLayer tileLayer = mock(TileLayer.class, withSettings().extraInterfaces(TileJSONProvider.class));
        when(tld.getTileLayer(eq(layerName))).thenReturn(tileLayer);
        when(tileLayer.getName()).thenReturn(layerName);
        when(tileLayer.isEnabled()).thenReturn(true);
        when(tileLayer.isAdvertised()).thenReturn(true);

        final MimeType mimeType1 = ImageMime.png;
        final MimeType mimeType2 = ApplicationMime.mapboxVector;

        // Mocking a tile layer supporting both png (raster) and mvt (vector)
        when(tileLayer.getMimeTypes()).thenReturn(Arrays.asList(mimeType1, mimeType2));

        Map<String, GridSubset> subsets = new HashMap<>();
        Map<SRS, List<GridSubset>> bySrs = new HashMap<>();

        GridSetBroker broker = gridsetBroker;

        for (String gsetName : gridSetNames) {
            GridSet gridSet = broker.get(gsetName);
            XMLGridSubset xmlGridSubset = new XMLGridSubset();
            String gridSetName = gridSet.getName();
            xmlGridSubset.setGridSetName(gridSetName);
            GridSubset gridSubSet = xmlGridSubset.getGridSubSet(broker);
            subsets.put(gsetName, gridSubSet);

            List<GridSubset> list = bySrs.get(gridSet.getSrs());
            if (list == null) {
                list = new ArrayList<>();
                bySrs.put(gridSet.getSrs(), list);
            }
            list.add(gridSubSet);

            when(tileLayer.getGridSubset(eq(gsetName))).thenReturn(gridSubSet);
        }

        for (SRS srs : bySrs.keySet()) {
            List<GridSubset> list = bySrs.get(srs);
            when(tileLayer.getGridSubsetsForSRS(eq(srs))).thenReturn(list);
        }
        when(tileLayer.getGridSubsets()).thenReturn(subsets.keySet());
        TileJSONProvider tileJSONProvider = (TileJSONProvider) tileLayer;
        when(tileJSONProvider.supportsTileJSON()).thenReturn(true);
        TileJSON json = new TileJSON();
        VectorLayerMetadata metadata = new VectorLayerMetadata();
        metadata.setFields(Collections.singletonMap("FIELD", "TYPE"));
        json.setLayers(Collections.singletonList(metadata));
        when(tileJSONProvider.getTileJSON()).thenReturn(json);

        // sanity check
        for (String gsetName : gridSetNames) {
            assertTrue(tileLayer.getGridSubsets().contains(gsetName));
            assertNotNull(tileLayer.getGridSubset(gsetName));
        }

        return tileLayer;
    }

    @Test
    public void testGetCap() throws Exception {

        service = new WMTSService(sb, tld, null, mock(RuntimeStats.class));

        Map<String, String[]> kvp = new CaseInsensitiveMap<>();
        kvp.put("service", new String[] {"WMTS"});
        kvp.put("version", new String[] {"1.0.0"});
        kvp.put("request", new String[] {"GetCapabilities"});

        HttpServletRequest req = mock(HttpServletRequest.class);
        MockHttpServletResponse resp = new MockHttpServletResponse();
        when(req.getCharacterEncoding()).thenReturn("UTF-8");
        when(req.getParameterMap()).thenReturn(kvp);

        {
            List<String> gridSetNames = Arrays.asList("GlobalCRS84Pixel", "GlobalCRS84Scale", "EPSG:4326");

            TileLayer tileLayer = mockTileLayer("mockLayer", gridSetNames, Collections.emptyList());
            TileLayer tileLayerUn = mockTileLayer("mockLayerUnadv", gridSetNames, Collections.emptyList(), false);

            when(tld.getLayerList()).thenReturn(Arrays.asList(tileLayer, tileLayerUn));
            when(tld.getLayerListFiltered()).thenReturn(Arrays.asList(tileLayer, tileLayerUn));

            // add styles
            StringParameterFilter styles = new StringParameterFilter();
            styles.setKey("STYLES");
            styles.setValues(Arrays.asList("style-a", "style-b"));
            when(tileLayer.getParameterFilters()).thenReturn(Collections.singletonList(styles));
            // add legend info for style-a
            LegendInfo legendInfo1 = new LegendInfoBuilder()
                    .withStyleName("style-a-legend")
                    .withWidth(250)
                    .withHeight(500)
                    .withFormat("image/jpeg")
                    .withCompleteUrl("https://some-url?some-parameter=value1&another-parameter=value2")
                    .build();
            Map<String, LegendInfo> legends = new HashMap<>();
            legends.put("style-a", legendInfo1);
            // add legend info for style-b
            LegendInfo legendInfo2 = new LegendInfoBuilder()
                    .withStyleName("styla-b-legend")
                    .withWidth(125)
                    .withHeight(130)
                    .withFormat("image/png")
                    .withCompleteUrl("https://some-url?some-parameter=value3&another-parameter=value4")
                    .withMinScale(5000D)
                    .withMaxScale(10000D)
                    .build();
            legends.put("style-b", legendInfo2);
            when(tileLayer.getLayerLegendsInfo()).thenReturn(legends);

            // add some layer metadata
            MetadataURL metadataURL =
                    new MetadataURL("some-type", "some-format", URLs.of("http://localhost:8080/some-url"));
            when(tileLayer.getMetadataURLs()).thenReturn(Collections.singletonList(metadataURL));
        }

        Conveyor conv = service.getConveyor(req, resp);
        assertNotNull(conv);

        final String layerName = conv.getLayerId();
        assertNull(layerName);

        assertEquals(Conveyor.RequestHandler.SERVICE, conv.reqHandler);
        WMTSGetCapabilities wmsCap = new WMTSGetCapabilities(
                tld, gridsetBroker, conv.servletReq, "http://localhost:8080", "/geowebcache", new NullURLMangler());
        wmsCap.writeResponse(conv.servletResp, mock(RuntimeStats.class));
        assertTrue(resp.containsHeader("content-disposition"));
        assertEquals("inline;filename=wmts-getcapabilities.xml", resp.getHeader("content-disposition"));

        // System.out.println(resp.getContentAsString());

        String result = resp.getContentAsString();

        // Ensure the advertised Layer is contained and the unadvertised not
        assertTrue(result.contains("mockLayer"));
        assertFalse(result.contains("mockLayerUnadv"));

        // Validator validator = new Validator(result);
        // validator.useXMLSchema(true);
        // validator.assertIsValid();

        Document doc = XMLUnit.buildTestDocument(result);
        XpathEngine xp = buildWMTSXPath();

        // check that with no keywords, there is no container ows:Keywords element (can be missing,
        // cannot be empty)
        assertEquals("0", xp.evaluate("count(//ows:Keywords)", doc));

        assertEquals("1", xp.evaluate("count(//wmts:Contents/wmts:Layer)", doc));
        assertEquals("1", xp.evaluate("count(//wmts:Contents/wmts:Layer[ows:Identifier='mockLayer'])", doc));
        assertEquals("2", xp.evaluate("count(//wmts:Contents/wmts:Layer/wmts:Style/ows:Identifier)", doc));
        assertEquals("1", xp.evaluate("count(//wmts:Contents/wmts:Layer/wmts:Style[ows:Identifier='style-a'])", doc));
        // checking that style-a has the correct legend url
        assertEquals(
                "1",
                xp.evaluate(
                        "count(//wmts:Contents/wmts:Layer/wmts:Style[ows:Identifier='style-a']/wmts:LegendURL"
                                + "[@width='250'][@height='500'][@format='image/jpeg'][@xlink:href='https://some-url?some-parameter=value1&another-parameter=value2'])",
                        doc));
        // checking that style-b has the correct legend url
        assertEquals(
                "1",
                xp.evaluate(
                        "count(//wmts:Contents/wmts:Layer/wmts:Style[ows:Identifier='style-b']/wmts:LegendURL"
                                + "[@width='125'][@height='130'][@format='image/png'][@minScaleDenominator='5000.0'][@maxScaleDenominator='10000.0']"
                                + "[@xlink:href='https://some-url?some-parameter=value3&another-parameter=value4'])",
                        doc));
        // checking that the layer has an associated metadata URL
        assertEquals(
                "1",
                xp.evaluate(
                        "count(//wmts:Contents/wmts:Layer/ows:Metadata[@xlink:href='http://localhost:8080/some-url'])",
                        doc));
        // checking that the layer has an associated tile resource URL, for each
        // supported image
        // format of the layer

        assertEquals(
                "1",
                xp.evaluate(
                        "count(//wmts:Contents/wmts:Layer/wmts:ResourceURL[@resourceType='tile']"
                                + "[@format='image/jpeg']"
                                + "[@template='http://localhost:8080/geowebcache"
                                + WMTSService.REST_PATH
                                + "/mockLayer/{style}/{TileMatrixSet}/{TileMatrix}/{TileRow}/{TileCol}?format=image/jpeg'])",
                        doc));
        assertEquals(
                "1",
                xp.evaluate(
                        "count(//wmts:Contents/wmts:Layer/wmts:ResourceURL[@resourceType='tile']"
                                + "[@format='image/png']"
                                + "[@template='http://localhost:8080/geowebcache"
                                + WMTSService.REST_PATH
                                + "/mockLayer/{style}/{TileMatrixSet}/{TileMatrix}/{TileRow}/{TileCol}?format=image/png'])",
                        doc));
        // checking that the layer has an associated feature info resources URL, for
        // each supported
        // feature info format of the layer
        assertEquals(
                "1",
                xp.evaluate(
                        "count(//wmts:Contents/wmts:Layer/wmts:ResourceURL[@resourceType='FeatureInfo']"
                                + "[@format='text/plain']"
                                + "[@template='http://localhost:8080/geowebcache"
                                + WMTSService.REST_PATH
                                + "/mockLayer/{style}/{TileMatrixSet}/{TileMatrix}/{TileRow}/{TileCol}/{J}/{I}?format=text/plain'])",
                        doc));
        assertEquals(
                "1",
                xp.evaluate(
                        "count(//wmts:Contents/wmts:Layer/wmts:ResourceURL[@resourceType='FeatureInfo']"
                                + "[@format='text/html']"
                                + "[@template='http://localhost:8080/geowebcache"
                                + WMTSService.REST_PATH
                                + "/mockLayer/{style}/{TileMatrixSet}/{TileMatrix}/{TileRow}/{TileCol}/{J}/{I}?format=text/html'])",
                        doc));
        assertEquals(
                "1",
                xp.evaluate(
                        "count(//wmts:Contents/wmts:Layer/wmts:ResourceURL[@resourceType='FeatureInfo']"
                                + "[@format='application/vnd.ogc.gml']"
                                + "[@template='http://localhost:8080/geowebcache"
                                + WMTSService.REST_PATH
                                + "/mockLayer/{style}/{TileMatrixSet}/{TileMatrix}/{TileRow}/{TileCol}/{J}/{I}?format=application/vnd.ogc.gml'])",
                        doc));
        // Checking the service metadata URL
        assertEquals(
                "1",
                xp.evaluate(
                        "count(//wmts:ServiceMetadataURL[@xlink:href='http://localhost:8080/geowebcache"
                                + WMTSService.SERVICE_PATH
                                + "?SERVICE=wmts&REQUEST=getcapabilities&VERSION=1.0.0'])",
                        doc));
        assertEquals(
                "1",
                xp.evaluate(
                        "count(//wmts:ServiceMetadataURL[@xlink:href='http://localhost:8080/geowebcache"
                                + WMTSService.REST_PATH
                                + "/WMTSCapabilities.xml'])",
                        doc));
        // check only the tile matrices actually used are declared
        String matrices = "/wmts:Capabilities/wmts:Contents/wmts:TileMatrixSet";
        assertEquals("3", xp.evaluate("count(" + matrices + ")", doc));
        // xpath would return an empty string if
        assertNotEquals("", xp.evaluate(matrices + "[ows:Identifier = 'EPSG:4326']", doc));
        assertNotEquals("", xp.evaluate(matrices + "[ows:Identifier = 'GlobalCRS84Scale']", doc));
        assertNotEquals("", xp.evaluate(matrices + "[ows:Identifier = 'GlobalCRS84Pixel']", doc));
    }

    @Test
    public void testGetCapWithExtensions() throws Exception {
        // setup some WMTS extensions
        List<WMTSExtension> extensions = new ArrayList<>();
        extensions.add(new WMTSExtension() {
            @Override
            public String[] getSchemaLocations() {
                return new String[] {"name-space schema-location"};
            }

            @Override
            public void registerNamespaces(XMLBuilder xml) throws IOException {
                xml.attribute("xmlns:custom", "custom");
            }

            @Override
            public void encodedOperationsMetadata(XMLBuilder xml) throws IOException {
                xml.startElement("custom-metadata");
                xml.endElement("custom-metadata");
            }

            @Override
            public List<OperationMetadata> getExtraOperationsMetadata() throws IOException {
                return Arrays.asList(
                        new OperationMetadata("ExtraOperation1"),
                        new OperationMetadata("ExtraOperation2", "custom-url"));
            }

            @Override
            public ServiceInformation getServiceInformation() {
                ServiceInformation serviceInformation = new ServiceInformation();
                serviceInformation.setTitle("custom-service");
                return serviceInformation;
            }

            @Override
            public Conveyor getConveyor(
                    HttpServletRequest request, HttpServletResponse response, StorageBroker storageBroker)
                    throws GeoWebCacheException, OWSException {
                return null;
            }

            @Override
            public boolean handleRequest(Conveyor conveyor) throws OWSException {
                return false;
            }

            @Override
            public void encodeLayer(XMLBuilder xmlBuilder, TileLayer tileLayer) throws IOException {
                xmlBuilder.simpleElement("extra-layer-metadata", "metadatada", true);
            }
        });
        extensions.add(new WMTSExtensionImpl() {
            @Override
            public ServiceInformation getServiceInformation() {
                ServiceInformation serviceInformation = new ServiceInformation();
                ServiceProvider serviceProvider = new ServiceProvider();
                serviceProvider.setProviderName("custom-provider");
                serviceInformation.setServiceProvider(serviceProvider);
                ServiceContact contactInformation = new ServiceContact();
                contactInformation.setPositionName("custom-position");
                serviceProvider.setServiceContact(contactInformation);
                return serviceInformation;
            }
        });
        extensions.add(new WMTSExtensionImpl());
        // mock execution context
        service = new WMTSService(sb, tld, null, mock(RuntimeStats.class));
        extensions.forEach(service::addExtension);
        Map<String, String[]> kvp = new CaseInsensitiveMap<>();
        kvp.put("service", new String[] {"WMTS"});
        kvp.put("version", new String[] {"1.0.0"});
        kvp.put("request", new String[] {"GetCapabilities"});
        HttpServletRequest req = mock(HttpServletRequest.class);
        MockHttpServletResponse resp = new MockHttpServletResponse();
        when(req.getCharacterEncoding()).thenReturn("UTF-8");
        when(req.getParameterMap()).thenReturn(kvp);
        List<String> gridSetNames = Arrays.asList("GlobalCRS84Pixel", "GlobalCRS84Scale", "EPSG:4326");
        TileLayer tileLayer = mockTileLayer("mockLayer", gridSetNames, Collections.emptyList());
        when(tld.getLayerList()).thenReturn(Collections.singletonList(tileLayer));
        when(tld.getLayerListFiltered()).thenReturn(Collections.singletonList(tileLayer));

        Conveyor conv = service.getConveyor(req, resp);
        assertNotNull(conv);
        assertEquals(Conveyor.RequestHandler.SERVICE, conv.reqHandler);
        // perform the get capabilities request
        WMTSGetCapabilities wmsCap = new WMTSGetCapabilities(
                tld,
                gridsetBroker,
                conv.servletReq,
                "http://localhost:8080",
                "/service/wmts",
                new NullURLMangler(),
                extensions);
        wmsCap.writeResponse(conv.servletResp, mock(RuntimeStats.class));
        assertTrue(resp.containsHeader("content-disposition"));
        assertEquals("inline;filename=wmts-getcapabilities.xml", resp.getHeader("content-disposition"));
        String result = resp.getContentAsString();
        assertTrue(result.contains("xmlns:custom=\"custom\""));
        assertTrue(result.contains("name-space schema-location"));
        // instantiate the xpath engine
        Document doc = XMLUnit.buildTestDocument(result);
        XpathEngine xpath = buildWMTSXPath();
        // checking that we have the service extra information
        assertEquals("1", xpath.evaluate("count(//wmts:custom-metadata)", doc));
        assertEquals("1", xpath.evaluate("count(//ows:ServiceIdentification[ows:Title='custom-service'])", doc));
        assertEquals("1", xpath.evaluate("count(//ows:ServiceProvider[ows:ProviderName='custom-provider'])", doc));
        assertEquals(
                "1",
                xpath.evaluate(
                        "count(//ows:ServiceProvider/ows:ServiceContact[ows:PositionName='custom-position'])", doc));
        // checking that the extra operations were encoded
        assertEquals(
                "1", xpath.evaluate("count(//ows:OperationsMetadata/ows:Operation[@name='ExtraOperation1'])", doc));
        assertEquals(
                "1",
                xpath.evaluate(
                        "count(//ows:OperationsMetadata/ows:Operation[@name='ExtraOperation1']"
                                + "/ows:DCP/ows:HTTP/ows:Get[@xlink:href='http://localhost:8080/service/wmts/service/wmts?'])",
                        doc));
        assertEquals(
                "1", xpath.evaluate("count(//ows:OperationsMetadata/ows:Operation[@name='ExtraOperation2'])", doc));
        assertEquals(
                "1",
                xpath.evaluate(
                        "count(//ows:OperationsMetadata/ows:Operation[@name='ExtraOperation2']"
                                + "/ows:DCP/ows:HTTP/ows:Get[@xlink:href='custom-url?'])",
                        doc));
        // checking that layer extra metadata was encoded
        xpath.evaluate("count(//wmts:Contents/wmts:Layer[wmts:extra-layer-metadata='metadatada'])", doc);
    }

    @Test
    public void testGetCapServiceInfo() throws Exception {
        TileLayerDispatcher tldx = mockTileLayerDispatcher();

        service = new WMTSService(sb, tldx, null, mock(RuntimeStats.class));

        Map<String, String[]> kvp = new CaseInsensitiveMap<>();
        kvp.put("service", new String[] {"WMTS"});
        kvp.put("version", new String[] {"1.0.0"});
        kvp.put("request", new String[] {"GetCapabilities"});

        HttpServletRequest req = mock(HttpServletRequest.class);
        MockHttpServletResponse resp = new MockHttpServletResponse();
        when(req.getCharacterEncoding()).thenReturn("UTF-8");
        when(req.getParameterMap()).thenReturn(kvp);

        {
            List<String> gridSetNames =
                    Arrays.asList("GlobalCRS84Pixel", "GlobalCRS84Scale", "EPSG:4326", "EPSG:900913");

            TileLayer tileLayer = mockTileLayer("mockLayer", gridSetNames, Collections.emptyList());
            TileLayer tileLayerUn = mockTileLayer("mockLayerUnadv", gridSetNames, Collections.emptyList(), false);
            when(tld.getLayerList()).thenReturn(Arrays.asList(tileLayer, tileLayerUn));
            when(tld.getLayerListFiltered()).thenReturn(Arrays.asList(tileLayer, tileLayerUn));

            GridSubset wgs84Subset = mock(GridSubset.class);
            when(wgs84Subset.getOriginalExtent()).thenReturn(new BoundingBox(-42d, -24d, 40d, 50d));
            GridSubset googleSubset = mock(GridSubset.class);
            when(googleSubset.getOriginalExtent())
                    .thenReturn(new BoundingBox(1_000_000d, 2_000_000d, 1_000_000d, 2_000_000d));
            when(tileLayer.getGridSubsetForSRS(SRS.getEPSG4326())).thenReturn(wgs84Subset);
            when(tileLayer.getGridSubsetForSRS(SRS.getEPSG900913())).thenReturn(googleSubset);
        }

        Conveyor conv = service.getConveyor(req, resp);
        assertNotNull(conv);

        final String layerName = conv.getLayerId();
        assertNull(layerName);

        assertEquals(Conveyor.RequestHandler.SERVICE, conv.reqHandler);
        WMTSGetCapabilities wmsCap = new WMTSGetCapabilities(
                tldx, gridsetBroker, conv.servletReq, "http://localhost:8080", "/geowebcache", new NullURLMangler());
        wmsCap.writeResponse(conv.servletResp, mock(RuntimeStats.class));
        assertTrue(resp.containsHeader("content-disposition"));
        assertEquals("inline;filename=wmts-getcapabilities.xml", resp.getHeader("content-disposition"));

        // System.out.println(resp.getContentAsString());

        String result = resp.getContentAsString();

        assertTrue(result.contains("ServiceContact"));

        // Validator validator = new Validator(result);
        // validator.useXMLSchema(true);
        // validator.assertIsValid();

        Document doc = XMLUnit.buildTestDocument(result);
        XpathEngine xpath = buildWMTSXPath();
        assertEquals("John Smith", xpath.evaluate("//ows:IndividualName", doc));
    }

    @Test
    public void testGetCapOneWGS84BBox() throws Exception {

        service = new WMTSService(sb, tld, null, mock(RuntimeStats.class));

        Map<String, String[]> kvp = new CaseInsensitiveMap<>();
        kvp.put("service", new String[] {"WMTS"});
        kvp.put("version", new String[] {"1.0.0"});
        kvp.put("request", new String[] {"GetCapabilities"});

        HttpServletRequest req = mock(HttpServletRequest.class);
        MockHttpServletResponse resp = new MockHttpServletResponse();
        when(req.getCharacterEncoding()).thenReturn("UTF-8");
        when(req.getParameterMap()).thenReturn(kvp);

        {
            List<String> gridSetNames =
                    Arrays.asList("GlobalCRS84Pixel", "GlobalCRS84Scale", "EPSG:4326", "EPSG:900913");

            TileLayer tileLayer = mockTileLayer("mockLayer", gridSetNames, Collections.emptyList());
            TileLayer tileLayerUn = mockTileLayer("mockLayerUnadv", gridSetNames, Collections.emptyList(), false);
            when(tld.getLayerList()).thenReturn(Arrays.asList(tileLayer, tileLayerUn));
            when(tld.getLayerListFiltered()).thenReturn(Arrays.asList(tileLayer, tileLayerUn));

            GridSubset wgs84Subset = mock(GridSubset.class);
            when(wgs84Subset.getOriginalExtent()).thenReturn(new BoundingBox(-42d, -24d, 40d, 50d));
            GridSubset googleSubset = mock(GridSubset.class);
            when(googleSubset.getOriginalExtent())
                    .thenReturn(new BoundingBox(1_000_000d, 2_000_000d, 1_000_000d, 2_000_000d));
            when(tileLayer.getGridSubsetForSRS(SRS.getEPSG4326())).thenReturn(wgs84Subset);
            when(tileLayer.getGridSubsetForSRS(SRS.getEPSG900913())).thenReturn(googleSubset);
        }

        Conveyor conv = service.getConveyor(req, resp);
        assertNotNull(conv);

        final String layerName = conv.getLayerId();
        assertNull(layerName);

        assertEquals(Conveyor.RequestHandler.SERVICE, conv.reqHandler);
        WMTSGetCapabilities wmsCap = new WMTSGetCapabilities(
                tld, gridsetBroker, conv.servletReq, "http://localhost:8080", "/geowebcache", new NullURLMangler());
        wmsCap.writeResponse(conv.servletResp, mock(RuntimeStats.class));
        assertTrue(resp.containsHeader("content-disposition"));
        assertEquals("inline;filename=wmts-getcapabilities.xml", resp.getHeader("content-disposition"));

        // System.out.println(resp.getContentAsString());

        String result = resp.getContentAsString();

        // Ensure the advertised Layer is contained and the unadvertised not
        assertTrue(result.contains("mockLayer"));
        assertFalse(result.contains("mockLayerUnadv"));

        // Validator validator = new Validator(result);
        // validator.useXMLSchema(true);
        // validator.assertIsValid();

        Document doc = XMLUnit.buildTestDocument(result);
        XpathEngine xpath = buildWMTSXPath();

        assertEquals("1", xpath.evaluate("count(//ows:WGS84BoundingBox)", doc));
    }

    @Test
    public void testGetCapWebMercatorQuadTopLeftCorner() throws Exception {
        TileLayer tileLayer = mockTileLayer("mockLayer", List.of("WebMercatorQuad"), List.of());
        when(tld.getLayerListFiltered()).thenReturn(List.of(tileLayer));

        MockHttpServletResponse resp = new MockHttpServletResponse();
        MockHttpServletRequest req = new MockHttpServletRequest();
        WMTSGetCapabilities capabilities = new WMTSGetCapabilities(
                tld, gridsetBroker, req, "http://localhost:8080", "/geowebcache", new NullURLMangler());
        capabilities.writeResponse(resp, mock(RuntimeStats.class));

        Document doc = XMLUnit.buildTestDocument(resp.getContentAsString());
        String path = "//wmts:TileMatrixSet[ows:Identifier='WebMercatorQuad']/wmts:TileMatrix[1]/wmts:TopLeftCorner";
        // EPSG:3857 axis order is (easting, northing)
        assertEquals("-2.003750834E7 2.003750834E7", buildWMTSXPath().evaluate(path, doc));
    }

    @Test
    public void testGetCapUnboundedStyleFilter() throws Exception {

        service = new WMTSService(sb, tld, null, mock(RuntimeStats.class));

        Map<String, String[]> kvp = new CaseInsensitiveMap<>();
        kvp.put("service", new String[] {"WMTS"});
        kvp.put("version", new String[] {"1.0.0"});
        kvp.put("request", new String[] {"GetCapabilities"});

        HttpServletRequest req = mock(HttpServletRequest.class);
        MockHttpServletResponse resp = new MockHttpServletResponse();
        when(req.getCharacterEncoding()).thenReturn("UTF-8");
        when(req.getParameterMap()).thenReturn(kvp);

        {
            List<String> gridSetNames = Arrays.asList("GlobalCRS84Pixel", "GlobalCRS84Scale", "EPSG:4326");

            ParameterFilter styleFilter = mock(ParameterFilter.class);
            when(styleFilter.isUserVisible()).thenReturn(true);
            when(styleFilter.getKey()).thenReturn("STYLES");
            when(styleFilter.getDefaultValue()).thenReturn("Foo");
            when(styleFilter.getLegalValues()).thenReturn(null);

            TileLayer tileLayer = mockTileLayer("mockLayer", gridSetNames, Collections.singletonList(styleFilter));
            when(tld.getLayerList()).thenReturn(Arrays.asList(tileLayer));
            when(tld.getLayerListFiltered()).thenReturn(Arrays.asList(tileLayer));
        }

        Conveyor conv = service.getConveyor(req, resp);
        assertNotNull(conv);

        final String layerName = conv.getLayerId();
        assertNull(layerName);

        assertEquals(Conveyor.RequestHandler.SERVICE, conv.reqHandler);
        WMTSGetCapabilities wmsCap = new WMTSGetCapabilities(
                tld, gridsetBroker, conv.servletReq, "http://localhost:8080", "/geowebcache", new NullURLMangler());
        wmsCap.writeResponse(conv.servletResp, mock(RuntimeStats.class));
        assertTrue(resp.containsHeader("content-disposition"));
        assertEquals("inline;filename=wmts-getcapabilities.xml", resp.getHeader("content-disposition"));

        // System.out.println(resp.getContentAsString());

        String result = resp.getContentAsString();

        // Validator validator = new Validator(result);
        // validator.useXMLSchema(true);
        // validator.assertIsValid();

        Document doc = XMLUnit.buildTestDocument(result);
        XpathEngine xpath = buildWMTSXPath();

        assertEquals("1", xpath.evaluate("count(//wmts:Contents/wmts:Layer)", doc));
        assertEquals("1", xpath.evaluate("count(//wmts:Contents/wmts:Layer[ows:Identifier='mockLayer'])", doc));
        assertEquals("1", xpath.evaluate("count(//wmts:Contents/wmts:Layer/wmts:Style/ows:Identifier)", doc));
        assertEquals("", xpath.evaluate("//wmts:Contents/wmts:Layer/wmts:Style/ows:Identifier", doc));
    }

    @Test
    public void testGetCapEmptyStyleFilter() throws Exception {

        service = new WMTSService(sb, tld, null, mock(RuntimeStats.class));

        Map<String, String[]> kvp = new CaseInsensitiveMap<>();
        kvp.put("service", new String[] {"WMTS"});
        kvp.put("version", new String[] {"1.0.0"});
        kvp.put("request", new String[] {"GetCapabilities"});

        HttpServletRequest req = mock(HttpServletRequest.class);
        MockHttpServletResponse resp = new MockHttpServletResponse();
        when(req.getCharacterEncoding()).thenReturn("UTF-8");
        when(req.getParameterMap()).thenReturn(kvp);

        {
            List<String> gridSetNames = Arrays.asList("GlobalCRS84Pixel", "GlobalCRS84Scale", "EPSG:4326");

            ParameterFilter styleFilter = mock(ParameterFilter.class);
            when(styleFilter.isUserVisible()).thenReturn(true);
            when(styleFilter.getKey()).thenReturn("STYLES");
            when(styleFilter.getDefaultValue()).thenReturn("Foo");
            when(styleFilter.getLegalValues()).thenReturn(Collections.emptyList());

            TileLayer tileLayer = mockTileLayer("mockLayer", gridSetNames, Collections.singletonList(styleFilter));
            when(tld.getLayerList()).thenReturn(Arrays.asList(tileLayer));
            when(tld.getLayerListFiltered()).thenReturn(Arrays.asList(tileLayer));
        }

        Conveyor conv = service.getConveyor(req, resp);
        assertNotNull(conv);

        final String layerName = conv.getLayerId();
        assertNull(layerName);

        assertEquals(Conveyor.RequestHandler.SERVICE, conv.reqHandler);
        WMTSGetCapabilities wmsCap = new WMTSGetCapabilities(
                tld, gridsetBroker, conv.servletReq, "http://localhost:8080", "/geowebcache", new NullURLMangler());
        wmsCap.writeResponse(conv.servletResp, mock(RuntimeStats.class));
        assertTrue(resp.containsHeader("content-disposition"));
        assertEquals("inline;filename=wmts-getcapabilities.xml", resp.getHeader("content-disposition"));

        // System.out.println(resp.getContentAsString());

        String result = resp.getContentAsString();

        //        Validator validator = new Validator(result);
        //        validator.useXMLSchema(true);
        //        validator.assertIsValid();

        Document doc = XMLUnit.buildTestDocument(result);
        XpathEngine xpath = buildWMTSXPath();

        assertEquals("1", xpath.evaluate("count(//wmts:Contents/wmts:Layer)", doc));
        assertEquals("1", xpath.evaluate("count(//wmts:Contents/wmts:Layer[ows:Identifier='mockLayer'])", doc));
        assertEquals("1", xpath.evaluate("count(//wmts:Contents/wmts:Layer/wmts:Style/ows:Identifier)", doc));
        assertEquals("", xpath.evaluate("//wmts:Contents/wmts:Layer/wmts:Style/ows:Identifier", doc));
    }

    @Test
    public void testGetCapMultipleStyles() throws Exception {

        service = new WMTSService(sb, tld, null, mock(RuntimeStats.class));

        Map<String, String[]> kvp = new CaseInsensitiveMap<>();
        kvp.put("service", new String[] {"WMTS"});
        kvp.put("version", new String[] {"1.0.0"});
        kvp.put("request", new String[] {"GetCapabilities"});

        HttpServletRequest req = mock(HttpServletRequest.class);
        MockHttpServletResponse resp = new MockHttpServletResponse();
        when(req.getCharacterEncoding()).thenReturn("UTF-8");
        when(req.getParameterMap()).thenReturn(kvp);

        {
            List<String> gridSetNames = Arrays.asList("GlobalCRS84Pixel", "GlobalCRS84Scale", "EPSG:4326");

            ParameterFilter styleFilter = mock(ParameterFilter.class);
            when(styleFilter.isUserVisible()).thenReturn(true);
            when(styleFilter.getKey()).thenReturn("STYLES");
            when(styleFilter.getDefaultValue()).thenReturn("Foo");
            when(styleFilter.getLegalValues()).thenReturn(Arrays.asList("Foo", "Bar", "Baz"));

            TileLayer tileLayer = mockTileLayer("mockLayer", gridSetNames, Collections.singletonList(styleFilter));
            when(tld.getLayerList()).thenReturn(Arrays.asList(tileLayer));
            when(tld.getLayerListFiltered()).thenReturn(Arrays.asList(tileLayer));
        }

        Conveyor conv = service.getConveyor(req, resp);
        assertNotNull(conv);

        final String layerName = conv.getLayerId();
        assertNull(layerName);

        assertEquals(Conveyor.RequestHandler.SERVICE, conv.reqHandler);
        WMTSGetCapabilities wmsCap = new WMTSGetCapabilities(
                tld, gridsetBroker, conv.servletReq, "http://localhost:8080", "/geowebcache", new NullURLMangler());
        wmsCap.writeResponse(conv.servletResp, mock(RuntimeStats.class));
        assertTrue(resp.containsHeader("content-disposition"));
        assertEquals("inline;filename=wmts-getcapabilities.xml", resp.getHeader("content-disposition"));

        // System.out.println(resp.getContentAsString());

        String result = resp.getContentAsString();

        // Validator validator = new Validator(result);
        // validator.useXMLSchema(true);
        // validator.assertIsValid();

        Document doc = XMLUnit.buildTestDocument(result);
        XpathEngine xpath = buildWMTSXPath();

        assertEquals("1", xpath.evaluate("count(//wmts:Contents/wmts:Layer)", doc));
        assertEquals("1", xpath.evaluate("count(//wmts:Contents/wmts:Layer[ows:Identifier='mockLayer'])", doc));
        // There should be three styles
        assertEquals(
                "3",
                xpath.evaluate(
                        "count(//wmts:Contents/wmts:Layer[ows:Identifier='mockLayer']/wmts:Style/ows:Identifier)",
                        doc));
        // Exactly one should be marked default
        assertEquals(
                "1",
                xpath.evaluate(
                        "count(//wmts:Contents/wmts:Layer[ows:Identifier='mockLayer']/wmts:Style[@isDefault='true']/ows:Identifier)",
                        doc));
        // That one should be 'Foo'
        assertEquals(
                "1",
                xpath.evaluate(
                        "count(//wmts:Contents/wmts:Layer[ows:Identifier='mockLayer']/wmts:Style[@isDefault='true']/ows:Identifier[text()='Foo'])",
                        doc));
        // Each of Bar and Baz should also occur
        assertEquals(
                "1",
                xpath.evaluate(
                        "count(//wmts:Contents/wmts:Layer[ows:Identifier='mockLayer']/wmts:Style/ows:Identifier[text()='Bar'])",
                        doc));
        assertEquals(
                "1",
                xpath.evaluate(
                        "count(//wmts:Contents/wmts:Layer[ows:Identifier='mockLayer']/wmts:Style/ows:Identifier[text()='Baz'])",
                        doc));
    }

    private static XpathEngine buildWMTSXPath() {
        Map<String, String> namespaces = new HashMap<>();
        namespaces.put("xlink", "http://www.w3.org/1999/xlink");
        namespaces.put("xsi", "http://www.w3.org/2001/XMLSchema-instance");
        namespaces.put("ows", "http://www.opengis.net/ows/1.1");
        namespaces.put("wmts", "http://www.opengis.net/wmts/1.0");
        XMLUnit.setXpathNamespaceContext(new SimpleNamespaceContext(namespaces));
        XpathEngine xpath = XMLUnit.newXpathEngine();
        return xpath;
    }

    /**
     * Generates a layer with "elevation" and "time" dimensions and mime types "image/png" , "image/jpeg" , "text/plain"
     * , "text/html" , "application/vnd.ogc.gml" then checks if in the capabilities documents each <ResourceURL>
     * elements contains both the dimensions components.
     */
    @Test
    public void testGetCapWithMultipleDimensions() throws Exception {

        service = new WMTSService(sb, tld, null, mock(RuntimeStats.class));

        Map<String, String[]> kvp = new CaseInsensitiveMap<>();
        kvp.put("service", new String[] {"WMTS"});
        kvp.put("version", new String[] {"1.0.0"});
        kvp.put("request", new String[] {"GetCapabilities"});

        HttpServletRequest req = mock(HttpServletRequest.class);
        MockHttpServletResponse resp = new MockHttpServletResponse();
        when(req.getCharacterEncoding()).thenReturn("UTF-8");
        when(req.getParameterMap()).thenReturn(kvp);

        {
            List<String> gridSetNames = Arrays.asList("GlobalCRS84Pixel", "GlobalCRS84Scale", "EPSG:4326");

            ParameterFilter styleFilter = mock(ParameterFilter.class);
            when(styleFilter.isUserVisible()).thenReturn(true);
            when(styleFilter.getKey()).thenReturn("STYLES");
            when(styleFilter.getDefaultValue()).thenReturn("Foo");
            when(styleFilter.getLegalValues()).thenReturn(Arrays.asList("Foo", "Bar", "Baz"));

            ParameterFilter elevationDimension = mock(ParameterFilter.class);
            when(elevationDimension.isUserVisible()).thenReturn(true);
            when(elevationDimension.getKey()).thenReturn("elevation");
            when(elevationDimension.getDefaultValue()).thenReturn("0");
            when(elevationDimension.getLegalValues()).thenReturn(Arrays.asList("0", "200", "400", "600"));

            ParameterFilter timeDimension = mock(ParameterFilter.class);
            when(timeDimension.isUserVisible()).thenReturn(true);
            when(timeDimension.getKey()).thenReturn("time");
            when(timeDimension.getDefaultValue()).thenReturn("2016-02-23T03:00:00.00");
            when(timeDimension.getLegalValues()).thenReturn(Collections.emptyList());

            TileLayer tileLayer = mockTileLayer(
                    "mockLayer", gridSetNames, Arrays.asList(styleFilter, elevationDimension, timeDimension));
            when(tld.getLayerList()).thenReturn(Arrays.asList(tileLayer));
            when(tld.getLayerListFiltered()).thenReturn(Arrays.asList(tileLayer));
        }

        Conveyor conv = service.getConveyor(req, resp);
        assertNotNull(conv);

        final String layerName = conv.getLayerId();
        assertNull(layerName);

        assertEquals(Conveyor.RequestHandler.SERVICE, conv.reqHandler);
        WMTSGetCapabilities wmsCap = new WMTSGetCapabilities(
                tld, gridsetBroker, conv.servletReq, "http://localhost:8080", "/geowebcache", new NullURLMangler());
        wmsCap.writeResponse(conv.servletResp, mock(RuntimeStats.class));
        assertTrue(resp.containsHeader("content-disposition"));
        assertEquals("inline;filename=wmts-getcapabilities.xml", resp.getHeader("content-disposition"));

        String result = resp.getContentAsString();

        Document doc = XMLUnit.buildTestDocument(result);
        XpathEngine xpath = buildWMTSXPath();

        assertEquals("1", xpath.evaluate("count(//wmts:Contents/wmts:Layer)", doc));
        assertEquals("1", xpath.evaluate("count(//wmts:Contents/wmts:Layer[ows:Identifier='mockLayer'])", doc));

        assertEquals(
                "5",
                xpath.evaluate(
                        "count(//wmts:Contents/wmts:Layer/wmts:ResourceURL"
                                + "[contains(@template,'&elevation={elevation}&time={time}')])",
                        doc));

        assertEquals("2", xpath.evaluate("count(//wmts:Contents/wmts:Layer/wmts:Dimension/ows:Identifier)", doc));
    }

    @Test
    public void testGetTileWithStyle() throws Exception {

        service = new WMTSService(sb, tld, null, mock(RuntimeStats.class));

        Map<String, String[]> kvp = new CaseInsensitiveMap<>();
        kvp.put("service", new String[] {"WMTS"});
        kvp.put("version", new String[] {"1.0.0"});
        kvp.put("request", new String[] {"GetTile"});
        kvp.put("layer", new String[] {"mockLayer"});
        kvp.put("format", new String[] {"image/png"});
        kvp.put("TileMatrixSet", new String[] {"GlobalCRS84Pixel"});
        kvp.put("TileMatrix", new String[] {"GlobalCRS84Pixel:1"});
        kvp.put("TileRow", new String[] {"0"});
        kvp.put("TileCol", new String[] {"0"});
        kvp.put("Style", new String[] {"Bar"}); // Note singular as required by WMTS

        HttpServletRequest req = mock(HttpServletRequest.class);
        MockHttpServletResponse resp = new MockHttpServletResponse();
        // when(req.getCharacterEncoding()).thenReturn("UTF-8");
        when(req.getParameterMap()).thenReturn(kvp);

        {
            List<String> gridSetNames = Arrays.asList("GlobalCRS84Pixel", "GlobalCRS84Scale", "EPSG:4326");

            ParameterFilter styleFilter = mock(ParameterFilter.class);
            when(styleFilter.isUserVisible()).thenReturn(true);
            when(styleFilter.getKey()).thenReturn("STYLES");
            when(styleFilter.getDefaultValue()).thenReturn("Foo");
            when(styleFilter.getLegalValues()).thenReturn(Arrays.asList("Foo", "Bar", "Baz"));

            TileLayer tileLayer = mockTileLayer("mockLayer", gridSetNames, Collections.singletonList(styleFilter));

            // Style parameter should have been made plural by the time
            // getModifiableParameters is
            // called.
            Map<String, String> map = new HashMap<>();
            map.put("STYLES", "Bar");
            when(tileLayer.getModifiableParameters(
                            argThat(m -> hasEntry(
                                            equalToIgnoringCase("styles"), arrayContaining(equalToIgnoringCase("Bar")))
                                    .matches(m)),
                            any()))
                    .thenReturn(Collections.unmodifiableMap(map));
            when(tld.getLayerList()).thenReturn(Arrays.asList(tileLayer));
            when(tld.getLayerListFiltered()).thenReturn(Arrays.asList(tileLayer));
        }

        Conveyor conv = service.getConveyor(req, resp);
        assertNotNull(conv);

        final String layerName = conv.getLayerId();
        assertEquals("mockLayer", layerName);

        assertThat(conv, instanceOf(ConveyorTile.class));

        ConveyorTile tile = (ConveyorTile) conv;

        Map<String, String> parameters = tile.getParameters();
        assertThat(parameters, hasEntry("STYLES", "Bar")); // Changed to plural, as used by WMS.
    }

    @Test
    public void testDispatchCustomOperations() throws Exception {
        // instantiating all the necessary machinery to perform the request
        service = new WMTSService(sb, tld, null, mock(RuntimeStats.class));
        Map<String, String[]> kvp = new CaseInsensitiveMap<>();
        kvp.put("service", new String[] {"WMTS"});
        kvp.put("version", new String[] {"1.0.0"});
        kvp.put("request", new String[] {"CustomOperation"});
        HttpServletRequest req = mock(HttpServletRequest.class);
        MockHttpServletResponse resp = new MockHttpServletResponse();
        when(req.getCharacterEncoding()).thenReturn("UTF-8");
        when(req.getParameterMap()).thenReturn(kvp);
        // setup a wmts extension
        service.addExtension(new WMTSExtensionImpl() {

            @Override
            public Conveyor getConveyor(
                    HttpServletRequest request, HttpServletResponse response, StorageBroker storageBroker)
                    throws GeoWebCacheException, OWSException {
                if ((request.getParameterMap().get("request")[0]).equalsIgnoreCase("CustomOperation")) {
                    Conveyor conveyor = new ConveyorTile(sb, null, req, resp);
                    conveyor.setHint("CustomOperation");
                    return conveyor;
                }
                return null;
            }

            @Override
            public boolean handleRequest(Conveyor conveyor) throws OWSException {
                if (conveyor.getHint().equalsIgnoreCase("CustomOperation")) {
                    try (OutputStream os = conveyor.servletResp.getOutputStream()) {
                        os.write("CustomOperation Result".getBytes());
                        os.flush();
                    } catch (IOException exception) {
                        throw new RuntimeException(exception);
                    }
                    return true;
                }
                return false;
            }
        });
        // invoke the custom operation
        Conveyor conveyor = service.getConveyor(req, resp);
        assertThat(conveyor, notNullValue());
        service.handleRequest(conveyor);
        assertThat(resp.getContentAsString(), equalTo("CustomOperation Result"));
    }

    @Test
    public void testGetFeatureInfo() throws Exception {
        Conveyor conveyor =
                runGetFeatureInfo("50", "50", "TEST FEATURE INFO", "image/png", XMLMime.gml.getMimeType(), false);

        service.handleRequest(conveyor);
        // fail("Expected SecurityException");

        MockHttpServletResponse resp = (MockHttpServletResponse) conveyor.servletResp;
        assertThat(resp.getContentAsString(), equalTo("TEST FEATURE INFO"));
    }

    @Test
    public void testFeatureInfoInvalidColumn() throws Exception {
        // one off, 255 is the actual max
        checkFeatureInfoInvalidIJ("256", "50", "I");
    }

    @Test
    public void testFeatureInfoInvalidRow() throws Exception {
        // one off, 255 is the actual max
        checkFeatureInfoInvalidIJ("50", "256", "J");
    }

    private void checkFeatureInfoInvalidIJ(String i, String j, String locator)
            throws GeoWebCacheException, OWSException {
        Conveyor conv = runGetFeatureInfo(i, j, "TEST RESPONSE", "image/png", XMLMime.gml.getMimeType(), false);

        OWSException exception = assertThrows(OWSException.class, () -> service.handleRequest(conv));
        assertEquals(locator, exception.getLocator());
        assertEquals("PointIJOutOfRange", exception.getExceptionCode());
    }

    @Test
    public void testFeatureInfoMissingFormat() throws Exception {
        OWSException exception = assertThrows(
                OWSException.class,
                () -> runGetFeatureInfo("20", "50", "TEST RESPONSE", null, XMLMime.gml.getMimeType(), true));

        assertEquals("FORMAT", exception.getLocator());
        assertEquals("MissingParameterValue", exception.getExceptionCode());
    }

    private Conveyor runGetFeatureInfo(
            String i, String j, String response, String tileFormat, String infoFormat, boolean citeCompliant)
            throws GeoWebCacheException, OWSException {
        SecurityDispatcher secDisp = mock(SecurityDispatcher.class);
        when(secDisp.isSecurityEnabled()).thenReturn(false);

        GeoWebCacheDispatcher gwcd = mock(GeoWebCacheDispatcher.class);
        when(gwcd.getServletPrefix()).thenReturn(null);

        GridSetBroker gsb = mock(GridSetBroker.class);

        service = new WMTSService(sb, tld, gsb, mock(RuntimeStats.class), new NullURLMangler(), gwcd) {
            @Override
            protected boolean isCiteCompliant() {
                return citeCompliant;
            }
        };
        service.setSecurityDispatcher(secDisp);

        GridSubset subset = mock(GridSubset.class);
        GridSet set = mock(GridSet.class);

        when(subset.getName()).thenReturn("testGridset");
        when(subset.getGridSet()).thenReturn(set);
        when(subset.boundsFromIndex(any())).thenReturn(new BoundingBox(0, 0, 180, 90));

        when(set.getTileHeight()).thenReturn(256);
        when(set.getTileWidth()).thenReturn(256);

        String layerName = "mockLayer";
        TileLayer tileLayer = mock(TileLayer.class);
        when(tld.getTileLayer(layerName)).thenReturn(tileLayer);
        when(tld.getLayerList()).thenReturn(Collections.singleton(tileLayer));
        when(tld.getLayerListFiltered()).thenReturn(Collections.singleton(tileLayer));
        when(tileLayer.getGridSubset("testGridset")).thenReturn(subset);
        when(tileLayer.getInfoMimeTypes()).thenReturn(Collections.singletonList(XMLMime.gml));
        // doThrow(new SecurityException()).when(secDisp).checkSecurity(Mockito.any());

        MockHttpServletRequest req = new MockHttpServletRequest();
        MockHttpServletResponse resp = new MockHttpServletResponse();

        req.addParameter("service", "WMTS");
        req.addParameter("version", "1.0.0");
        req.addParameter("request", "GetFeatureInfo");
        req.addParameter("layer", layerName);
        if (tileFormat != null) req.addParameter("format", tileFormat);
        req.addParameter("tilematrixset", "testGridset");
        req.addParameter("tilematrix", "testGridset:2");
        req.addParameter("tilerow", "3");
        req.addParameter("tilecol", "4");
        if (infoFormat != null) req.addParameter("infoformat", infoFormat);
        req.addParameter("i", i);
        req.addParameter("j", j);
        req.setRequestURI("/geowebcache/service/wmts?service=WMTS&version=1.0.0&request=GetFeatureInfo"
                + "&layer="
                + layerName
                + "&format=image/png&tilematrixset=testGridset"
                + "&tilematrix=testGridset:2&tilerow=3&tilecol=4&infoformat="
                + infoFormat);
        req.setPathInfo("service/wmts");

        when(subset.getNumTilesHigh(2)).thenReturn(7L);
        when(subset.getGridIndex("testGridset:2")).thenReturn(2L);
        when(subset.getCoverage(2)).thenReturn(new long[] {1, 1, 8, 8});

        Conveyor conv = service.getConveyor(req, resp);

        assertThat(conv, hasProperty("gridSetId", equalTo("testGridset")));

        when(tileLayer.getFeatureInfo(
                        any(ConveyorTile.class),
                        any(BoundingBox.class),
                        Mockito.anyInt(),
                        Mockito.anyInt(),
                        Mockito.anyInt(),
                        Mockito.anyInt()))
                .thenReturn(new ByteArrayResource(response.getBytes()));

        assertThat(conv, hasProperty("hint", equalTo("GetFeatureInfo".toLowerCase())));
        assertThat(conv, hasProperty("requestHandler", equalTo(RequestHandler.SERVICE)));
        return conv;
    }

    @Test
    public void testGetFeatureInfoSecure() throws Exception {
        SecurityDispatcher secDisp = mock(SecurityDispatcher.class);
        when(secDisp.isSecurityEnabled()).thenReturn(true);

        GeoWebCacheDispatcher gwcd = mock(GeoWebCacheDispatcher.class);
        when(gwcd.getServletPrefix()).thenReturn(null);

        GridSetBroker gsb = mock(GridSetBroker.class);

        service = new WMTSService(sb, tld, gsb, mock(RuntimeStats.class), new NullURLMangler(), gwcd);
        service.setSecurityDispatcher(secDisp);

        GridSubset subset = mock(GridSubset.class);
        GridSet set = mock(GridSet.class);

        when(subset.getName()).thenReturn("testGridset");
        when(subset.getGridSet()).thenReturn(set);

        when(set.getTileHeight()).thenReturn(256);
        when(set.getTileWidth()).thenReturn(256);

        String layerName = "mockLayer";
        TileLayer tileLayer = mock(TileLayer.class);
        when(tld.getTileLayer(layerName)).thenReturn(tileLayer);
        when(tld.getLayerList()).thenReturn(Collections.singleton(tileLayer));
        when(tld.getLayerListFiltered()).thenReturn(Collections.singleton(tileLayer));
        when(tileLayer.getGridSubset("testGridset")).thenReturn(subset);
        when(tileLayer.getInfoMimeTypes()).thenReturn(Collections.singletonList(XMLMime.gml));
        doThrow(new SecurityException()).when(secDisp).checkSecurity(Mockito.any());

        MockHttpServletRequest req = new MockHttpServletRequest();
        MockHttpServletResponse resp = new MockHttpServletResponse();

        req.addParameter("service", "WMTS");
        req.addParameter("version", "1.0.0");
        req.addParameter("request", "GetFeatureInfo");
        req.addParameter("layer", layerName);
        req.addParameter("format", "image/png");
        req.addParameter("tilematrixset", "testGridset");
        req.addParameter("tilematrix", "testGridset:2");
        req.addParameter("tilerow", "3");
        req.addParameter("tilecol", "4");
        req.addParameter("infoformat", XMLMime.gml.getMimeType());
        req.addParameter("i", "20");
        req.addParameter("j", "50");
        req.setRequestURI("/geowebcache/service/wmts?service=WMTS&version=1.0.0&request=GetFeatureInfo"
                + "&layer="
                + layerName
                + "&format=image/png&tilematrixset=testGridset"
                + "&tilematrix=testGridset:2&tilerow=3&tilecol=4&infoformat="
                + XMLMime.gml.getMimeType());

        when(subset.getNumTilesHigh(2)).thenReturn(7L);
        when(subset.getGridIndex("testGridset:2")).thenReturn(2L);
        when(subset.getCoverage(2)).thenReturn(new long[] {1, 1, 8, 8});

        Conveyor conv = service.getConveyor(req, resp);

        assertThat(conv, hasProperty("gridSetId", equalTo("testGridset")));

        when(tileLayer.getFeatureInfo(
                        any(ConveyorTile.class),
                        any(BoundingBox.class),
                        Mockito.anyInt(),
                        Mockito.anyInt(),
                        Mockito.anyInt(),
                        Mockito.anyInt()))
                .thenReturn(new ByteArrayResource("TEST FEATURE INFO".getBytes()));

        assertThat(conv, hasProperty("hint", equalTo("GetFeatureInfo".toLowerCase())));
        assertThat(conv, hasProperty("requestHandler", equalTo(RequestHandler.SERVICE)));

        try {
            service.handleRequest(conv);
            fail("Expected SecurityException");
        } catch (SecurityException ex) {
            assertThat(resp.getContentAsString(), not(containsString("TEST FEATURE INFO")));
        }
    }

    /**
     * Verifies that GetCapabilities builds distinct query parameter maps for the service and REST URLs so each one can
     * be mutated independently before final serialization.
     */
    @Test
    public void testGetCapabilitiesQueryMaps() throws Exception {
        ProjectTokenCapabilitiesResult result = runProjectTokenCapabilitiesScenario();

        // Expect two separate invocations: one for the service backlink and one for
        // the REST capabilities backlink.
        assertTrue(result.capturedQueryMaps.size() >= 2);
        assertTrue(
                result.capturedPaths.stream().anyMatch(path -> path.contains(WMTSService.SERVICE_PATH.substring(1))));
        assertTrue(result.capturedPaths.stream().anyMatch(path -> path.contains(WMTSService.REST_PATH.substring(1))));

        // The two query maps must not be shared, and both must carry the propagated
        // project token before serialization.
        assertNotSame(result.capturedQueryMaps.get(0), result.capturedQueryMaps.get(1));
        assertTrue(result.capturedQueryMaps.stream().allMatch(map -> "abc123".equals(map.get("projecttoken"))));
    }

    /**
     * Verifies that GetCapabilities serializes WMTS backlinks with propagated security parameters appended after the
     * endpoint-specific query parameters.
     */
    @Test
    public void testGetCapabilitiesQueryParamsPlacement() throws Exception {
        ProjectTokenCapabilitiesResult result = runProjectTokenCapabilitiesScenario();
        Document doc = result.document;
        XpathEngine xpath = buildWMTSXPath();

        assertEquals(
                "1",
                xpath.evaluate(
                        "count(//wmts:Contents/wmts:Layer/wmts:ResourceURL[@resourceType='tile']"
                                + "[@format='image/png']"
                                + "[contains(@template,'/mockLayer/{style}/{TileMatrixSet}/{TileMatrix}/{TileRow}/{TileCol}?format=image/png&time={time}&elevation={elevation}&projecttoken=abc123')])",
                        doc));
        assertEquals(
                "1",
                xpath.evaluate(
                        "count(//wmts:Contents/wmts:Layer/wmts:ResourceURL[@resourceType='FeatureInfo']"
                                + "[@format='text/plain']"
                                + "[contains(@template,'/mockLayer/{style}/{TileMatrixSet}/{TileMatrix}/{TileRow}/{TileCol}/{J}/{I}?format=text/plain&time={time}&elevation={elevation}&projecttoken=abc123')])",
                        doc));
        assertEquals(
                "1",
                xpath.evaluate(
                        "count(//wmts:Contents/wmts:Layer/wmts:ResourceURL[@resourceType='TileJSON']"
                                + "[@format='application/json']"
                                + "[contains(@template,'/mockLayer/{style}/tilejson/png?format=application/json&projecttoken=abc123')])",
                        doc));
        assertEquals(
                "1",
                xpath.evaluate(
                        "count(//wmts:ServiceMetadataURL[contains(@xlink:href,'SERVICE=wmts&REQUEST=getcapabilities&VERSION=1.0.0&projecttoken=abc123')])",
                        doc));
        assertEquals(
                "1",
                xpath.evaluate(
                        "count(//wmts:ServiceMetadataURL[contains(@xlink:href,'/WMTSCapabilities.xml?projecttoken=abc123')])",
                        doc));
        assertEquals(
                "1",
                xpath.evaluate(
                        "count(//ows:OperationsMetadata/ows:Operation[@name='GetCapabilities']"
                                + "/ows:DCP/ows:HTTP/ows:Get[contains(@xlink:href,'?projecttoken=abc123&')])",
                        doc));
        assertEquals(
                "1",
                xpath.evaluate(
                        "count(//ows:OperationsMetadata/ows:Operation[@name='GetTile']"
                                + "/ows:DCP/ows:HTTP/ows:Get[contains(@xlink:href,'?projecttoken=abc123&')])",
                        doc));
        assertEquals(
                "1",
                xpath.evaluate(
                        "count(//ows:OperationsMetadata/ows:Operation[@name='GetFeatureInfo']"
                                + "/ows:DCP/ows:HTTP/ows:Get[contains(@xlink:href,'?projecttoken=abc123&')])",
                        doc));
    }

    /**
     * Verifies that the GetCapabilities {@code base_url} parameter overrides the service backlinks while REST resource
     * URLs continue to use the regular servlet base URL.
     */
    @Test
    public void testGetCapabilitiesHonorsForcedBaseUrl() throws Exception {
        ProjectTokenCapabilitiesResult result = runProjectTokenCapabilitiesScenario("https://proxy.example.com");
        XpathEngine xpath = buildWMTSXPath();

        assertEquals(
                "1",
                xpath.evaluate(
                        "count(//wmts:ServiceMetadataURL[contains(@xlink:href,'https://proxy.example.com')])",
                        result.document));
        assertTrue(result.capturedBaseUrls.contains("https://proxy.example.com"));
        assertTrue(result.capturedBaseUrls.contains("http://localhost"));
    }

    /**
     * Verifies that {@code operationsMetadata} propagates the service query parameters (e.g. the security token added
     * by a registered {@link URLMangler}) to a {@code WMTSExtension}-supplied {@code OperationMetadata} even when that
     * extension provides its own custom base URL instead of {@code urls.serviceBaseUrl()}.
     */
    @Test
    public void testGetCapabilitiesQueryParamPropagatesToExtensionCustomBaseUrl() throws Exception {
        WMTSExtension extension = new WMTSExtensionImpl() {
            @Override
            public List<OperationMetadata> getExtraOperationsMetadata() throws IOException {
                return Collections.singletonList(
                        new OperationMetadata("ExtraOperation", "http://extension.example.com/custom"));
            }
        };

        ProjectTokenCapabilitiesResult result =
                runProjectTokenCapabilitiesScenario(Collections.singletonList(extension));
        XpathEngine xpath = buildWMTSXPath();

        assertEquals(
                "1",
                xpath.evaluate(
                        "count(//ows:OperationsMetadata/ows:Operation[@name='ExtraOperation']"
                                + "/ows:DCP/ows:HTTP/ows:Get[@xlink:href='http://extension.example.com/custom?projecttoken=abc123&'])",
                        result.document));
    }

    private ProjectTokenCapabilitiesResult runProjectTokenCapabilitiesScenario() throws Exception {
        return runProjectTokenCapabilitiesScenario(Collections.emptyList(), null);
    }

    private ProjectTokenCapabilitiesResult runProjectTokenCapabilitiesScenario(List<WMTSExtension> extraExtensions)
            throws Exception {
        return runProjectTokenCapabilitiesScenario(extraExtensions, null);
    }

    private ProjectTokenCapabilitiesResult runProjectTokenCapabilitiesScenario(String forcedBaseUrl) throws Exception {
        return runProjectTokenCapabilitiesScenario(Collections.emptyList(), forcedBaseUrl);
    }

    private ProjectTokenCapabilitiesResult runProjectTokenCapabilitiesScenario(
            List<WMTSExtension> extraExtensions, String forcedBaseUrl) throws Exception {
        // Capture the paths and query maps passed to the URL mangler so we can
        // verify that service and REST backlinks are built from separate inputs.
        List<Map<String, String>> capturedQueryMaps = new ArrayList<>();
        List<String> capturedPaths = new ArrayList<>();
        List<String> capturedBaseUrls = new ArrayList<>();
        // Record the WMTS URL-building calls while still returning a plausible URL
        // string so the GetCapabilities flow can complete normally.
        URLMangler recordingUrlMangler = new URLMangler() {
            @Override
            public void mangleURL(
                    StringBuilder baseURL,
                    StringBuilder path,
                    Map<String, String> queryParameters,
                    URLMangler.URLType type) {
                capturedBaseUrls.add(baseURL.toString());
                capturedPaths.add(path.toString());
                queryParameters.put("projecttoken", "abc123");
                capturedQueryMaps.add(new HashMap<>(queryParameters));
            }
        };
        // Wire the service with the recording mangler and a minimal dispatcher so we
        // can run the GetCapabilities request end to end.
        GeoWebCacheDispatcher gwcd = mock(GeoWebCacheDispatcher.class);
        when(gwcd.getServletPrefix()).thenReturn(null);
        service = new WMTSService(sb, tld, gridsetBroker, mock(RuntimeStats.class), recordingUrlMangler, gwcd);
        extraExtensions.forEach(service::addExtension);

        // Provide one layer and one gridset so the capabilities document includes the
        // backlinks that exercise this code path.
        List<String> gridSetNames = Arrays.asList("EPSG:900913");
        TileLayer tileLayer = mockTileLayerWithJSONSupport("mockLayer", gridSetNames);
        when(tileLayer.getInfoMimeTypes())
                .thenReturn(Collections.singletonList(MimeType.createFromFormat("text/plain")));
        ParameterFilter time = mock(ParameterFilter.class);
        when(time.isUserVisible()).thenReturn(true);
        when(time.getKey()).thenReturn("time");
        when(time.getDefaultValue()).thenReturn("2024-01-01");
        when(time.getLegalValues()).thenReturn(Collections.singletonList("2024-01-01"));
        ParameterFilter elevation = mock(ParameterFilter.class);
        when(elevation.isUserVisible()).thenReturn(true);
        when(elevation.getKey()).thenReturn("elevation");
        when(elevation.getDefaultValue()).thenReturn("0");
        when(elevation.getLegalValues()).thenReturn(Collections.singletonList("0"));
        when(tileLayer.getParameterFilters()).thenReturn(Arrays.asList(time, elevation));
        when(tld.getLayerList()).thenReturn(Collections.singletonList(tileLayer));
        when(tld.getLayerListFiltered()).thenReturn(Collections.singletonList(tileLayer));

        // Build a GetCapabilities request and let the WMTS service handle it.
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setPathInfo("geowebcache/service/wmts");
        req.addParameter("service", "WMTS");
        req.addParameter("request", "GetCapabilities");
        if (forcedBaseUrl != null) {
            req.addParameter("base_url", forcedBaseUrl);
        }
        MockHttpServletResponse resp = new MockHttpServletResponse();

        Conveyor conv = service.getConveyor(req, resp);
        assertNotNull(conv);

        service.handleRequest(conv);

        return new ProjectTokenCapabilitiesResult(
                capturedBaseUrls,
                capturedQueryMaps,
                capturedPaths,
                XMLUnit.buildTestDocument(resp.getContentAsString()));
    }

    private static final class ProjectTokenCapabilitiesResult {
        private final List<String> capturedBaseUrls;
        private final List<Map<String, String>> capturedQueryMaps;
        private final List<String> capturedPaths;
        private final Document document;

        private ProjectTokenCapabilitiesResult(
                List<String> capturedBaseUrls,
                List<Map<String, String>> capturedQueryMaps,
                List<String> capturedPaths,
                Document document) {
            this.capturedBaseUrls = capturedBaseUrls;
            this.capturedQueryMaps = capturedQueryMaps;
            this.capturedPaths = capturedPaths;
            this.document = document;
        }
    }

    @Test
    public void testGetCapWithTileJSONDifferentUrls() throws Exception {

        service = new WMTSService(sb, tld, null, mock(RuntimeStats.class));

        Map<String, String[]> kvp = new CaseInsensitiveMap<>();
        kvp.put("service", new String[] {"WMTS"});
        kvp.put("version", new String[] {"1.0.0"});
        kvp.put("request", new String[] {"GetCapabilities"});

        HttpServletRequest req = mock(HttpServletRequest.class);
        MockHttpServletResponse resp = new MockHttpServletResponse();
        when(req.getCharacterEncoding()).thenReturn("UTF-8");
        when(req.getParameterMap()).thenReturn(kvp);

        List<String> gridSetNames = Arrays.asList("EPSG:900913");
        TileLayer tileLayer = mockTileLayerWithJSONSupport("mockLayer", gridSetNames);
        when(tld.getLayerList()).thenReturn(Collections.singletonList(tileLayer));
        when(tld.getLayerListFiltered()).thenReturn(Collections.singletonList(tileLayer));

        Conveyor conv = service.getConveyor(req, resp);
        assertNotNull(conv);

        final String layerName = conv.getLayerId();
        assertNull(layerName);

        assertEquals(Conveyor.RequestHandler.SERVICE, conv.reqHandler);
        WMTSGetCapabilities wmsCap = new WMTSGetCapabilities(
                tld, gridsetBroker, conv.servletReq, "http://localhost:8080", "/geowebcache", new NullURLMangler());
        wmsCap.writeResponse(conv.servletResp, mock(RuntimeStats.class));
        assertTrue(resp.containsHeader("content-disposition"));
        assertEquals("inline;filename=wmts-getcapabilities.xml", resp.getHeader("content-disposition"));
        String result = resp.getContentAsString();

        assertTrue(result.contains("mockLayer"));

        Document doc = XMLUnit.buildTestDocument(result);
        XpathEngine xpath = buildWMTSXPath();

        assertEquals("1", xpath.evaluate("count(//wmts:Contents/wmts:Layer)", doc));
        assertEquals("1", xpath.evaluate("count(//wmts:Contents/wmts:Layer[ows:Identifier='mockLayer'])", doc));

        assertEquals(
                "1",
                xpath.evaluate(
                        "count(//wmts:Contents/wmts:Layer/wmts:ResourceURL[@resourceType='TileJSON']"
                                + "[@format='application/json']"
                                + "[@template='http://localhost:8080/geowebcache"
                                + WMTSService.REST_PATH
                                + "/mockLayer/{style}/tilejson/png?format=application/json'])",
                        doc));

        assertEquals(
                "1",
                xpath.evaluate(
                        "count(//wmts:Contents/wmts:Layer/wmts:ResourceURL[@resourceType='TileJSON']"
                                + "[@format='application/json']"
                                + "[@template='http://localhost:8080/geowebcache"
                                + WMTSService.REST_PATH
                                + "/mockLayer/{style}/tilejson/pbf?format=application/json'])",
                        doc));

        // Sending the above 2 getTileJson urls
        // Vector tilejson
        kvp.put("request", new String[] {"GetTileJSON"});
        kvp.put("tileformat", new String[] {"pbf"});
        when(req.getParameterMap()).thenReturn(kvp);
        conv = service.getConveyor(req, resp);
        result = writeTileJsonResponse((ConveyorTile) conv, tileLayer, resp);
        assertTrue(
                result.contains(
                        "\"tiles\":[\"http://localhost/service/wmts/rest/mockLayer/EPSG:900913/EPSG:900913:{z}/{y}/{x}?format=application/vnd.mapbox-vector-tile\"]"));

        // Raster tilejson
        kvp.put("tileformat", new String[] {"png"});
        when(req.getParameterMap()).thenReturn(kvp);
        conv = service.getConveyor(req, resp);
        result = writeTileJsonResponse((ConveyorTile) conv, tileLayer, resp);
        assertTrue(
                result.contains(
                        "\"tiles\":[\"http://localhost/service/wmts/rest/mockLayer/EPSG:900913/EPSG:900913:{z}/{y}/{x}?format=image/png\"]"));
    }

    private String writeTileJsonResponse(ConveyorTile conv, TileLayer tileLayer, MockHttpServletResponse resp)
            throws UnsupportedEncodingException {
        WMTSTileJSON tileJSON = new WMTSTileJSON(
                conv, new WMTSUrlBuilder("http://localhost", "http://localhost", "", new NullURLMangler()), null);
        tileJSON.writeResponse(tileLayer);
        return resp.getContentAsString();
    }
}
