package hu.blackbelt.judo.generator.psm.jaxrs.test;

//import hu.blackbelt.judo.generator.psm.jaxrs.test.api.DefaultApi;
//import hu.blackbelt.judo.psm.generator.restassured.test.api.actiongrouptest.GalaxyCreateRequest;
//import io.restassured.response.Response;
//import org.junit.jupiter.api.Disabled;
//
//import java.util.HashMap;
//import java.util.Map;

import hu.blackbelt.judo.dao.api.DAO;
import hu.blackbelt.judo.psm.generator.restassured.test.api.actiongrouptest._extension.view._QueryCustomizerGalaxy;
import hu.blackbelt.judo.psm.generator.restassured.test.api.actiongrouptest.view.GalaxyCreateRequest;
import hu.blackbelt.judo.psm.generator.restassured.test.api.actiongrouptest.view.GalaxyResponse;
import hu.blackbelt.judo.psm.generator.restassured.test.api.restassured.actiongrouptest.god.God;
import hu.blackbelt.judo.psm.generator.restassured.test.api.restassured.actiongrouptest.helpers.DefaultApi;
import hu.blackbelt.judo.psm.generator.restassured.test.api.restassured.actiongrouptest.helpers.JSON;
import hu.blackbelt.judo.psm.generator.restassured.test.api.restassured.actiongrouptest.view.Galaxy;
import io.restassured.RestAssured;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Disabled;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class Test {

    @org.junit.jupiter.api.Test
    public void test() {
        JSON json = new JSON();
        hu.blackbelt.judo.psm.generator.restassured.test.api.restassured.actiongrouptest.helpers.ApiClient apiClient = hu.blackbelt.judo.psm.generator.restassured.test.api.restassured.actiongrouptest.helpers.ApiClient.api(new hu.blackbelt.judo.psm.generator.restassured.test.api.restassured.actiongrouptest.helpers.ApiClient.Config());
        DefaultApi defaultApi = apiClient._default();
        God god = new God(defaultApi);
        God.CreateInstanceGalaxies createInstanceGalaxies = god.createInstanceGalaxies();
        GalaxyCreateRequest galaxyCreateRequest = new GalaxyCreateRequest();
        galaxyCreateRequest.setName("AAAAAA");
        galaxyCreateRequest.setConstellation("Constellation");
        createInstanceGalaxies = createInstanceGalaxies.body(galaxyCreateRequest);
        createInstanceGalaxies = createInstanceGalaxies.xJudoMaskHeader("{constellation,darkMatter,intergalacticDust,interstellarMedium,magnitude,nakedEye,name,real}");
//        createInstanceGalaxies = createInstanceGalaxies.reqSpec((req) -> req.setUrlEncodingEnabled(false));
//        createInstanceGalaxies.reqSpec.setUrlEncodingEnabled(false);
        createInstanceGalaxies.reqSpec.log(LogDetail.ALL);
        System.out.println("========================================================");
//        System.out.println(hu.blackbelt.judo.psm.generator.restassured.test.api.restassured.actiongrouptest.helpers.ApiClient.BASE_URI + God.CreateInstanceGalaxies.REQ_URI);
        GalaxyResponse galaxyResponse = createInstanceGalaxies.execute((response) -> json.<GalaxyResponse>deserialize(response.getBody().asString(), GalaxyResponse.class));
        System.out.println(galaxyResponse.getName());
        System.out.println(galaxyResponse.getConstellation());
        System.out.println(galaxyResponse.getDiscovered());
        System.out.println(galaxyResponse.get__signedIdentifier());



        galaxyCreateRequest = galaxyCreateRequest.setName("BBBBBBBB");
        Response response = createInstanceGalaxies.execute();
        System.out.println(response.getBody().prettyPrint());

//        Galaxy galaxy = new Galaxy(defaultApi);
//        Galaxy.RefreshInstanceActionGroupTestViewGalaxy refreshInstanceActionGroupTestViewGalaxy = galaxy.refreshInstanceActionGroupTestViewGalaxy();
//        refreshInstanceActionGroupTestViewGalaxy = refreshInstanceActionGroupTestViewGalaxy.xJudoSignedIdentifierHeader(galaxyResponse.get__signedIdentifier());
////        refreshInstanceActionGroupTestViewGalaxy = refreshInstanceActionGroupTestViewGalaxy.xJudoMaskHeader("{constellation,darkMatter,discovered,intergalacticDust,interstellarMedium,magnitude,nakedEye,name,real}");
//        _QueryCustomizerGalaxy queryCustomizerGalaxy = new _QueryCustomizerGalaxy();
//        queryCustomizerGalaxy.set_mask("{constellation,darkMatter,discovered,intergalacticDust,interstellarMedium,magnitude,nakedEye,name,real}");
//        refreshInstanceActionGroupTestViewGalaxy = refreshInstanceActionGroupTestViewGalaxy.body(queryCustomizerGalaxy);
////        GalaxyResponse resp2 = refreshInstanceActionGroupTestViewGalaxy.execute(response -> response.getBody().as(GalaxyResponse.class));
//        Response resp2 = refreshInstanceActionGroupTestViewGalaxy.execute();
//        System.out.println("resp2:");
//        System.out.println(resp2.getBody().prettyPrint());
    }


//    @org.junit.jupiter.api.Test
//    public void test3() {
//        hu.blackbelt.judo.psm.generator.restassured.test.api.restassured.actiongrouptest.helpers.ApiClient apiClient = hu.blackbelt.judo.psm.generator.restassured.test.api.restassured.actiongrouptest.helpers.ApiClient.api(new hu.blackbelt.judo.psm.generator.restassured.test.api.restassured.actiongrouptest.helpers.ApiClient.Config());
//        DefaultApi defaultApi = apiClient._default();
//        God god = new God(defaultApi);
//        God.ListGalaxies listGalaxies = god.listGalaxies();
//        listGalaxies.reqSpec.log(LogDetail.ALL);
//        System.out.println("Test 3:");
//        System.out.println("========================================================");
////        System.out.println(hu.blackbelt.judo.psm.generator.restassured.test.api.restassured.actiongrouptest.helpers.ApiClient.BASE_URI + God.CreateInstanceGalaxies.REQ_URI);
////        GalaxyResponse galaxyResponse = createInstanceGalaxies.execute((response) -> response.getBody().as(GalaxyResponse.class));
////        System.out.println(galaxyResponse);
//        Response response = listGalaxies.execute();
//        System.out.println(response.getBody().prettyPrint());
//    }


//    @org.junit.jupiter.api.Test
//    public void test2() {
//        ApiClient apiClient = ApiClient.api(new ApiClient.Config());
//        DefaultApi defaultApi = apiClient._default();
//        DefaultApi.CreateInstanceGalaxiesOper createInstanceGalaxies = defaultApi.createInstanceGalaxies();
//        GalaxyCreateRequest galaxyCreateRequest = new GalaxyCreateRequest();
//        galaxyCreateRequest.setName("AAAAAA");
//        galaxyCreateRequest.setConstellation("Constellation");
//        Map<String, Object> data = new HashMap<>();
//        createInstanceGalaxies = createInstanceGalaxies.body(data);
//        System.out.println("========================================================");
////        System.out.println(ApiClient.BASE_URI + God.CreateInstanceGalaxies.REQ_URI);
////        GalaxyResponse galaxyResponse = createInstanceGalaxies.execute((response) -> response.getBody().as(GalaxyResponse.class));
////        System.out.println(galaxyResponse);
//        Response response = createInstanceGalaxies.execute((res) -> res);
//        System.out.println(response.getBody().prettyPrint());
//    }

//    @org.junit.jupiter.api.Test
//    public void test4() {
//        Response response = given()
//                .log().all()
//                .header("X-Judo-CountRecords", "true")
//                .contentType("application/json")
//                .accept("application/json")
//                .urlEncodingEnabled(false)
//                .post("http://localhost:8181/api/ActionGroupTest/God/God/God/God/galaxies/~list");
//
//        // Response ellenőrzése és kiíratása
//        System.out.println("Response Status Code: " + response.getStatusCode());
//        System.out.println("Response Body: " + response.getBody().prettyPrint());
//    }

}
