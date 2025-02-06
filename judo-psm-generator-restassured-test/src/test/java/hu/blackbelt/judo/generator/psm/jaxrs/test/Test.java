package hu.blackbelt.judo.generator.psm.jaxrs.test;

import hu.blackbelt.judo.psm.generator.restassured.test.api.applicationselectiontest.UserForActorWithRealm;
import hu.blackbelt.judo.psm.generator.restassured.test.api.applicationselectiontest.UserForActorWithRealmCreateRequest;
import hu.blackbelt.judo.psm.generator.restassured.test.api.relationtest.TransferObjectA;
import hu.blackbelt.judo.psm.generator.restassured.test.api.relationtest.TransferObjectACreateRequest;
import hu.blackbelt.judo.psm.generator.restassured.test.api.relationtest.TransferObjectC;
import hu.blackbelt.judo.psm.generator.restassured.test.api.relationtest.TransferObjectECreateRequest;
import hu.blackbelt.judo.psm.generator.restassured.test.api.relationtest._extension.QueryCustomizerTransferObjectA;
import hu.blackbelt.judo.psm.generator.restassured.test.api.restassured.applicationselectiontest.ActorWithRealm;
import hu.blackbelt.judo.psm.generator.restassured.test.api.restassured.relationtest.Actor;
import hu.blackbelt.judo.psm.generator.restassured.test.api.restassured.relationtest.helpers.ApiClient;
import io.restassured.filter.log.LogDetail;
import io.restassured.response.Response;
import org.junit.jupiter.api.Disabled;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class Test {


//    @org.junit.jupiter.api.Test
//    public void test() throws JsonProcessingException {
//        JSON json = new JSON();
//        hu.blackbelt.judo.psm.generator.restassured.test.api.restassured.actiongrouptest.helpers.ApiClient apiClient = hu.blackbelt.judo.psm.generator.restassured.test.api.restassured.actiongrouptest.helpers.ApiClient.api(new hu.blackbelt.judo.psm.generator.restassured.test.api.restassured.actiongrouptest.helpers.ApiClient.Config());
//        DefaultApi defaultApi = apiClient._default(ApiClient.BASE_URL_GOD);
//        God god = new God(defaultApi);
//        God.CreateInstanceGalaxies createInstanceGalaxies = god.createInstanceGalaxies();
//        GalaxyCreateRequest galaxyCreateRequest = new GalaxyCreateRequest();
//        galaxyCreateRequest.setName("AAAAAA");
//        galaxyCreateRequest.setConstellation("Constellation");
//        galaxyCreateRequest.setDiscovered(LocalDateTime.of(2025, 1,1, 11, 10, 0));
//        StarRequest starRequest1 = new StarRequest();
//        starRequest1.setName("star 1");
//        StarRequest starRequest2 = new StarRequest();
//        starRequest2.setName("star 2");
//        galaxyCreateRequest.setStars(Optional.of(List.of(starRequest1, starRequest2)));
//        MatterCreateRequest matterCreateRequest = new MatterCreateRequest();
//        matterCreateRequest.setMass(new BigDecimal(10));
//        matterCreateRequest.setShortNote("hfsdjfhsjkdhfsd");
//        matterCreateRequest.setType(MatterType.dark);
//        galaxyCreateRequest.setMatter(Optional.of(List.of(matterCreateRequest)));
////        String result = json.serializeJackson(galaxyCreateRequest);
////        System.out.println("result:");
////        System.out.println(result);
////        GalaxyResponse resp = json.deserializeJackson(result, GalaxyResponse.class);
////        System.out.println("response:");
////        System.out.println(resp.getName());
////        System.out.println(resp.getConstellation());
////        System.out.println(resp.getDiscovered());
//        createInstanceGalaxies = createInstanceGalaxies.body(galaxyCreateRequest);
//        createInstanceGalaxies = createInstanceGalaxies.xJudoMaskHeader("{constellation,name,discovered}");
////        createInstanceGalaxies = createInstanceGalaxies.reqSpec((req) -> req.setUrlEncodingEnabled(false));
////        createInstanceGalaxies.reqSpec.setUrlEncodingEnabled(false);
////        createInstanceGalaxies.reqSpec.log(LogDetail.ALL);
//        System.out.println("========================================================");
////        System.out.println(hu.blackbelt.judo.psm.generator.restassured.test.api.restassured.actiongrouptest.helpers.ApiClient.BASE_URI + God.CreateInstanceGalaxies.REQ_URI);
//        Response response = createInstanceGalaxies.executeAndReturnAsResponse();
////        GalaxyResponse galaxyResponse = createInstanceGalaxies.execute((response) -> {
////            try {
////                return json.<GalaxyResponse>deserializeJackson(response.getBody().asString(), GalaxyResponse.class);
////            } catch (JsonProcessingException e) {
////                throw new RuntimeException(e);
////            }
////        });
//        System.out.println(response.asString());
////        GalaxyResponse galaxyResponse = json.<GalaxyResponse>deserializeJackson(response.getBody().asString(), GalaxyResponse.class);
//        System.out.println("======================================================== resp");
//        GalaxyResponse galaxyResponse = response.as(GalaxyResponse.class);
//        System.out.println(galaxyResponse.getName());
//        System.out.println(galaxyResponse.getConstellation());
//        System.out.println(galaxyResponse.getDiscovered());
//        System.out.println(galaxyResponse.get__signedIdentifier());
//
////        God.CreateInstanceMatter createInstanceMatter = god.createInstanceMatter();
////        MatterCreateRequest matterCreateRequest = new MatterCreateRequest();
////        matterCreateRequest.setMass(new BigDecimal(10));
////        matterCreateRequest.setShortNote("hfsdjfhsjkdhfsd");
////        matterCreateRequest.setType(MatterType.dark);
////        createInstanceMatter.body(matterCreateRequest);
////        Response response = createInstanceMatter.execute();
////        MatterResponse matterResponse = response.as(MatterResponse.class);
////        System.out.println("========================================================================");
////        System.out.println(response.asString());
////        System.out.println(matterResponse.getType().getName());
//
//
////
////
////
////        galaxyCreateRequest.setName("AAAAB");
////        createInstanceGalaxies = createInstanceGalaxies.body(galaxyCreateRequest);
////        Response response = createInstanceGalaxies.execute();
////        System.out.println("========================================================");
////        System.out.println(response.getBody().prettyPrint());
////        galaxyResponse = response.getBody().as(GalaxyResponse.class);
////        System.out.println(galaxyResponse.getName());
////        System.out.println(galaxyResponse.getConstellation());
//
////        Galaxy galaxy = new Galaxy(defaultApi);
////        Galaxy.RefreshInstanceActionGroupTestViewGalaxy refreshInstanceActionGroupTestViewGalaxy = galaxy.refreshInstanceActionGroupTestViewGalaxy();
////        refreshInstanceActionGroupTestViewGalaxy = refreshInstanceActionGroupTestViewGalaxy.xJudoSignedIdentifierHeader(galaxyResponse.get__signedIdentifier());
//////        refreshInstanceActionGroupTestViewGalaxy = refreshInstanceActionGroupTestViewGalaxy.xJudoMaskHeader("{constellation,darkMatter,discovered,intergalacticDust,interstellarMedium,magnitude,nakedEye,name,real}");
////        _QueryCustomizerGalaxy queryCustomizerGalaxy = new _QueryCustomizerGalaxy();
////        queryCustomizerGalaxy.set_mask("{constellation,darkMatter,discovered,intergalacticDust,interstellarMedium,magnitude,nakedEye,name,real}");
////        refreshInstanceActionGroupTestViewGalaxy = refreshInstanceActionGroupTestViewGalaxy.body(queryCustomizerGalaxy);
//////        GalaxyResponse resp2 = refreshInstanceActionGroupTestViewGalaxy.execute(response -> response.getBody().as(GalaxyResponse.class));
////        Response resp2 = refreshInstanceActionGroupTestViewGalaxy.execute();
////        System.out.println("resp2:");
////        System.out.println(resp2.getBody().prettyPrint());
//    }

    @Disabled
    @org.junit.jupiter.api.Test
    public void test3() {

    }

    @Disabled
    @org.junit.jupiter.api.Test
    public void testRelationTest() {
        ApiClient apiClient = ApiClient.api(ApiClient.Config.apiConfig());
        Actor actor = apiClient.relationTestActor();
        List<TransferObjectA> transferObjectAS = actor.listTransferObjectA().execute();
        for (TransferObjectA response : transferObjectAS) {
            System.out.println("========================================================================");
            System.out.println(response.getField());
        }

        Actor.CreateInstanceTransferObjectA createInstanceTransferObjectA = actor.createInstanceTransferObjectA();
        TransferObjectACreateRequest body = new TransferObjectACreateRequest()
                .setField("New Transfer A")
                .setManyAggregationAssociation(Optional.of(List.of(new TransferObjectC().setField("C many"))))
                .setManyAggregationComposition(Optional.of(List.of(new TransferObjectECreateRequest().setField("E many"))))
                .setSingleAggregationAssociation(new TransferObjectC().setField("C single"))
                .setSingleAggregationComposition(new TransferObjectECreateRequest().setField("E single"));

        createInstanceTransferObjectA.body(body);
        TransferObjectA transferObjectAResponse = createInstanceTransferObjectA.execute();
        System.out.println("========================================================================");
        System.out.println(transferObjectAResponse.getField());
        System.out.println(transferObjectAResponse.getManyAggregationAssociation().get().get(0).getField());
        System.out.println(transferObjectAResponse.getManyAggregationComposition().get().get(0).getField());
        System.out.println(transferObjectAResponse.getSingleAggregationAssociation().getField());
        System.out.println(transferObjectAResponse.getSingleAggregationComposition().getField());

        hu.blackbelt.judo.psm.generator.restassured.test.api.restassured.relationtest.TransferObjectA transferObjectA = apiClient.relationTestTransferObjectA();
        hu.blackbelt.judo.psm.generator.restassured.test.api.restassured.relationtest.TransferObjectA.RefreshInstanceRelationTestTransferObjectA transferA = transferObjectA.refreshInstanceRelationTestTransferObjectA();
        transferA.xJudoSignedIdentifierHeader(transferObjectAResponse.get__signedIdentifier());
        QueryCustomizerTransferObjectA queryCustomizerTransferObjectA = new QueryCustomizerTransferObjectA()
                .set_mask("{field,manyAggregationAssociation{field},manyAggregationComposition{field},singleAggregationAssociation{field},singleAggregationComposition{field}}");
        transferA.body(queryCustomizerTransferObjectA);
        transferObjectAResponse = transferA.execute();

        System.out.println("========================================================================");
        System.out.println(transferObjectAResponse.getField());
        System.out.println(transferObjectAResponse.getManyAggregationAssociation().get().get(0).getField());
        System.out.println(transferObjectAResponse.getManyAggregationComposition().get().get(0).getField());
        System.out.println(transferObjectAResponse.getSingleAggregationAssociation().getField());
        System.out.println(transferObjectAResponse.getSingleAggregationComposition().getField());

        String aSignedIdentifier = transferObjectAResponse.get__signedIdentifier();

        body = new TransferObjectACreateRequest()
                .setField("New Transfer B")
                .setManyAggregationAssociation(Optional.of(List.of(transferObjectAResponse.getManyAggregationAssociation().get().get(0))))
                .setManyAggregationComposition(Optional.of(List.of(new TransferObjectECreateRequest().setField("E many"))))
                .setSingleAggregationAssociation(transferObjectAResponse.getSingleAggregationAssociation())
                .setSingleAggregationComposition(new TransferObjectECreateRequest().setField("E single"));

        createInstanceTransferObjectA.body(body);
        transferObjectAResponse = createInstanceTransferObjectA.execute();

        System.out.println("========================================================================");
        System.out.println(transferObjectAResponse.getField());
        System.out.println(transferObjectAResponse.getManyAggregationAssociation().get().get(0).getField());
        System.out.println(transferObjectAResponse.getManyAggregationComposition().get().get(0).getField());
        System.out.println(transferObjectAResponse.getSingleAggregationAssociation().getField());
        System.out.println(transferObjectAResponse.getSingleAggregationComposition().getField());

        transferObjectA = apiClient.relationTestTransferObjectA();
        transferA = transferObjectA.refreshInstanceRelationTestTransferObjectA();
        transferA.xJudoSignedIdentifierHeader(transferObjectAResponse.get__signedIdentifier());
        queryCustomizerTransferObjectA = new QueryCustomizerTransferObjectA()
                .set_mask("{field,manyAggregationAssociation{field},manyAggregationComposition{field},singleAggregationAssociation{field},singleAggregationComposition{field}}");
        transferA.body(queryCustomizerTransferObjectA);
        transferObjectAResponse = transferA.execute();

        System.out.println("========================================================================");
        System.out.println(transferObjectAResponse.getField());
        System.out.println(transferObjectAResponse.getManyAggregationAssociation().get().get(0).getField());
        System.out.println(transferObjectAResponse.getManyAggregationComposition().get().get(0).getField());
        System.out.println(transferObjectAResponse.getSingleAggregationAssociation().getField());
        System.out.println(transferObjectAResponse.getSingleAggregationComposition().getField());

        hu.blackbelt.judo.psm.generator.restassured.test.api.restassured.relationtest.TransferObjectA.UpdateInstanceRelationTestTransferObjectA updateInstanceRelationTestTransferObjectA = transferObjectA.updateInstanceRelationTestTransferObjectA();
        List<TransferObjectC> transferObjectCs = transferObjectAResponse.getManyAggregationAssociation().get();
        transferObjectCs.add(new TransferObjectC().setField("new transfer list c"));
        updateInstanceRelationTestTransferObjectA.body(transferObjectAResponse
                .setManyAggregationAssociation(Optional.of(transferObjectCs)));

        updateInstanceRelationTestTransferObjectA.xJudoSignedIdentifierHeader(transferObjectAResponse.get__signedIdentifier());
        transferObjectAResponse = updateInstanceRelationTestTransferObjectA.execute();

        System.out.println("========================================================================");
        System.out.println(transferObjectAResponse.getField());
        System.out.println(transferObjectAResponse.getManyAggregationAssociation().get().get(0).getField());
        System.out.println(transferObjectAResponse.getManyAggregationAssociation().get().get(1).getField());
        System.out.println(transferObjectAResponse.getManyAggregationComposition().get().get(0).getField());
        System.out.println(transferObjectAResponse.getSingleAggregationAssociation().getField());
        System.out.println(transferObjectAResponse.getSingleAggregationComposition().getField());

        hu.blackbelt.judo.psm.generator.restassured.test.api.restassured.relationtest.TransferObjectA.UnsetReferenceSingleAggregationAssociation singleAggregationAssociation = transferObjectA.unsetReferenceSingleAggregationAssociation();
        singleAggregationAssociation.xJudoSignedIdentifierHeader(transferObjectAResponse.get__signedIdentifier());
        singleAggregationAssociation.execute();

        transferA.xJudoSignedIdentifierHeader(transferObjectAResponse.get__signedIdentifier());
        queryCustomizerTransferObjectA = new QueryCustomizerTransferObjectA()
                .set_mask("{field,manyAggregationAssociation{field},manyAggregationComposition{field},singleAggregationAssociation{field},singleAggregationComposition{field}}");
        transferA.body(queryCustomizerTransferObjectA);
        transferObjectAResponse = transferA.execute();

        System.out.println("========================================================================");
        System.out.println(transferObjectAResponse.getField());
        System.out.println(transferObjectAResponse.getManyAggregationAssociation().get().get(0).getField());
        System.out.println(transferObjectAResponse.getManyAggregationAssociation().get().get(1).getField());
        System.out.println(transferObjectAResponse.getManyAggregationComposition().get().get(0).getField());
        System.out.println(transferObjectAResponse.getSingleAggregationAssociation());
        System.out.println(transferObjectAResponse.getSingleAggregationComposition().getField());

        updateInstanceRelationTestTransferObjectA = transferObjectA.updateInstanceRelationTestTransferObjectA();
        updateInstanceRelationTestTransferObjectA.xJudoSignedIdentifierHeader(transferObjectAResponse.get__signedIdentifier());
        updateInstanceRelationTestTransferObjectA.body(transferObjectAResponse
                .setSingleAggregationAssociation(new TransferObjectC().setField("mukodik a letrehozas")));
//                .setManyAggregationAssociation(Optional.of(transferObjectCs)));

        transferObjectAResponse = updateInstanceRelationTestTransferObjectA.execute();

        System.out.println("========================================================================");
        System.out.println(transferObjectAResponse.getField());
        System.out.println(transferObjectAResponse.getManyAggregationAssociation().get().get(0).getField());
        System.out.println(transferObjectAResponse.getManyAggregationAssociation().get().get(1).getField());
        System.out.println(transferObjectAResponse.getManyAggregationComposition().get().get(0).getField());
        System.out.println(transferObjectAResponse.getSingleAggregationAssociation().getField());
        System.out.println(transferObjectAResponse.getSingleAggregationComposition().getField());
    }

}
