package com.cae.clean_ontology;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OntologyInspectionTest {

    @Test
    void recognizesEachOntologyAnnotation() {
        assertTrue(Ontology.isBusinessEntity(Workspace.class));
        assertTrue(Ontology.isUseCase(RenameDocument.class));
        assertTrue(Ontology.isPort(DocumentStore.class));
        assertTrue(Ontology.isInboundDependency(WebhookRelay.class));
        assertTrue(Ontology.isOutboundDependency(WebhookRelay.class));

        assertFalse(Ontology.isBusinessEntity(Object.class));
        assertFalse(Ontology.isUseCase(Object.class));
        assertFalse(Ontology.isPort(Object.class));
        assertFalse(Ontology.isInboundDependency(Object.class));
        assertFalse(Ontology.isOutboundDependency(Object.class));
    }

    @Test
    void listsAllDeclaredOntologyRoles() {
        assertEquals(List.of(OntologyRole.BUSINESS_ENTITY), Ontology.rolesOf(Workspace.class));
        assertEquals(List.of(OntologyRole.USE_CASE), Ontology.rolesOf(RenameDocument.class));
        assertEquals(List.of(OntologyRole.PORT), Ontology.rolesOf(DocumentStore.class));
        assertEquals(List.of(OntologyRole.INBOUND_DEPENDENCY, OntologyRole.OUTBOUND_DEPENDENCY),
                Ontology.rolesOf(WebhookRelay.class));
        assertEquals(List.of(), Ontology.rolesOf(Object.class));
        assertThrows(UnsupportedOperationException.class, () -> Ontology.rolesOf(WebhookRelay.class).clear());
    }

    @Test
    void inspectsOnlyTheGivenType() {
        assertFalse(Ontology.isPort(DocumentStoreAdapter.class));
        assertEquals(List.of(OntologyRole.OUTBOUND_DEPENDENCY), Ontology.rolesOf(DocumentStoreAdapter.class));
        assertEquals(List.of(), Ontology.rolesOf(SpecializedRelay.class));
    }

    @Test
    void inspectsBusinessEntityRoles() {
        assertTrue(BusinessEntities.isActor(User.class));
        assertTrue(BusinessEntities.isResource(User.class));
        assertTrue(BusinessEntities.isResource(Workspace.class));
        assertTrue(BusinessEntities.isResource(AccountOverview.class));
        assertTrue(BusinessEntities.isOwner(Workspace.class));
        assertFalse(BusinessEntities.isActor(Workspace.class));
        assertFalse(BusinessEntities.isResource(Object.class));
        assertFalse(BusinessEntities.isOwner(User.class));

        assertEquals(List.of(BusinessEntity.Role.ACTOR, BusinessEntity.Role.RESOURCE),
                BusinessEntities.rolesOf(User.class));
        assertEquals(List.of(BusinessEntity.Role.OWNER, BusinessEntity.Role.RESOURCE),
                BusinessEntities.rolesOf(Workspace.class));
        assertEquals(List.of(), BusinessEntities.rolesOf(Object.class));
        assertEquals(List.of(BusinessEntity.Role.RESOURCE), BusinessEntities.rolesOf(AccountOverview.class));
        assertThrows(UnsupportedOperationException.class, () -> BusinessEntities.rolesOf(User.class).clear());
    }

    @BusinessEntity(roles = {BusinessEntity.Role.ACTOR, BusinessEntity.Role.RESOURCE})
    private record User(String id) {}

    @BusinessEntity(roles = BusinessEntity.Role.OWNER)
    private record Workspace(String id) {}

    @BusinessEntity(roles = {})
    private record AccountOverview(User user, Workspace workspace) {}

    @UseCase(boundary = UseCase.Boundary.EDGE, authorization = UseCase.Authorization.SCOPES,
            requirement = "documents.rename")
    private static class RenameDocument {}

    @Port(necessityType = Port.NecessityType.PERSISTENCE_LAYER)
    private interface DocumentStore {}

    @OutboundDependency
    private static class DocumentStoreAdapter implements DocumentStore {}

    @InboundDependency
    @OutboundDependency
    private static class WebhookRelay {}

    private static class SpecializedRelay extends WebhookRelay {}
}
