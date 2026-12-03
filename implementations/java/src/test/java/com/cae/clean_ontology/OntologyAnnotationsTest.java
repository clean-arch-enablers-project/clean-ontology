package com.cae.clean_ontology;

import org.junit.jupiter.api.Test;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OntologyAnnotationsTest {

    @Test
    void exposesOverlappingEntityRolesAndCanonicalNames() {
        var user = User.class.getDeclaredAnnotation(BusinessEntity.class);
        var overview = AccountOverview.class.getDeclaredAnnotation(BusinessEntity.class);
        var workspace = Workspace.class.getDeclaredAnnotation(BusinessEntity.class);

        assertArrayEquals(new String[]{"User"}, user.canonicalNames());
        assertArrayEquals(new BusinessEntity.Role[]{
                BusinessEntity.Role.ACTOR, BusinessEntity.Role.RESOURCE, BusinessEntity.Role.OWNER
        }, user.roles());
        assertArrayEquals(new String[]{"User", "Workspace"}, overview.canonicalNames());
        assertArrayEquals(new BusinessEntity.Role[]{BusinessEntity.Role.RESOURCE}, overview.roles());
        assertEquals(0, workspace.canonicalNames().length);
        assertArrayEquals(new BusinessEntity.Role[]{BusinessEntity.Role.OWNER}, workspace.roles());
    }

    @Test
    void identifiesBoundaryComponentsAndPortContracts() {
        assertTrue(DocumentController.class.isAnnotationPresent(InboundDependency.class));
        assertTrue(DocumentStoreAdapter.class.isAnnotationPresent(OutboundDependency.class));
        assertEquals(Port.NecessityType.PERSISTENCE_LAYER,
                DocumentStore.class.getDeclaredAnnotation(Port.class).necessityType());
        assertEquals(Port.NecessityType.EXTERNAL_SERVICE,
                DocumentNotifications.class.getDeclaredAnnotation(Port.class).necessityType());
    }

    @Test
    void declaresUseCasesAtTypeLevel() {
        assertArrayEquals(new ElementType[]{ElementType.TYPE}, UseCase.class.getDeclaredAnnotation(Target.class).value());
    }

    @Test
    void readsInternalScopeAndImpactMetadataFromAClass() {
        var declaration = SynchronizeMembership.class.getDeclaredAnnotation(UseCase.class);

        assertEquals(UseCase.Boundary.INTERNAL, declaration.boundary());
        assertEquals(UseCase.Authorization.SCOPES, declaration.authorization());
        assertEquals("membership.sync", declaration.requirement());
        assertArrayEquals(new Class<?>[]{Workspace.class}, declaration.affectedOwnerTypes());
        assertEquals(UseCase.OperationType.MANIPULATION, declaration.operationType());
    }

    @Test
    void readsAnEdgeScopeExpressionAndReadOperation() {
        var declaration = ViewDocument.class.getDeclaredAnnotation(UseCase.class);

        assertEquals(UseCase.Boundary.EDGE, declaration.boundary());
        assertEquals(UseCase.Authorization.SCOPES, declaration.authorization());
        assertEquals("documents.read AND workspace.read", declaration.requirement());
        assertArrayEquals(new Class<?>[]{Workspace.class}, declaration.affectedOwnerTypes());
        assertEquals(UseCase.OperationType.READ, declaration.operationType());
    }

    @Test
    void readsAnEdgeActionIdentifierAndMultipleOwnerTypesFromAClass() {
        var declaration = ChangeDocumentOwner.class.getDeclaredAnnotation(UseCase.class);

        assertEquals(UseCase.Boundary.EDGE, declaration.boundary());
        assertEquals(UseCase.Authorization.RBAC, declaration.authorization());
        assertEquals("change-document-owner", declaration.requirement());
        assertArrayEquals(new Class<?>[]{Workspace.class, User.class}, declaration.affectedOwnerTypes());
        assertEquals(UseCase.OperationType.MANIPULATION, declaration.operationType());
    }

    @Test
    void allowsOwnerTypesAndOperationTypeToBeOmitted() {
        var declaration = RebuildIndex.class.getDeclaredAnnotation(UseCase.class);

        assertEquals("index.rebuild", declaration.requirement());
        assertEquals(0, declaration.affectedOwnerTypes().length);
        assertEquals(UseCase.OperationType.UNSPECIFIED, declaration.operationType());
    }

    @BusinessEntity(canonicalNames = "User",
            roles = {BusinessEntity.Role.ACTOR, BusinessEntity.Role.RESOURCE, BusinessEntity.Role.OWNER})
    private record User(String id) {
    }

    @BusinessEntity(canonicalNames = {"User", "Workspace"})
    private record AccountOverview(User user, Workspace workspace) {
    }

    @BusinessEntity(roles = BusinessEntity.Role.OWNER)
    private record Workspace(String id) {
    }

    @InboundDependency
    private static class DocumentController {
    }

    @UseCase(boundary = UseCase.Boundary.INTERNAL, authorization = UseCase.Authorization.SCOPES,
            requirement = "membership.sync",
            affectedOwnerTypes = Workspace.class, operationType = UseCase.OperationType.MANIPULATION)
    private static class SynchronizeMembership {
    }

    @UseCase(boundary = UseCase.Boundary.EDGE, authorization = UseCase.Authorization.SCOPES,
            requirement = "documents.read AND workspace.read",
            affectedOwnerTypes = Workspace.class, operationType = UseCase.OperationType.READ)
    private static class ViewDocument {
    }

    @Port(necessityType = Port.NecessityType.PERSISTENCE_LAYER)
    private interface DocumentStore {
    }

    @Port(necessityType = Port.NecessityType.EXTERNAL_SERVICE)
    private interface DocumentNotifications {
    }

    @OutboundDependency
    private static class DocumentStoreAdapter implements DocumentStore {
    }

    @UseCase(boundary = UseCase.Boundary.EDGE, authorization = UseCase.Authorization.RBAC,
            requirement = "change-document-owner",
            affectedOwnerTypes = {Workspace.class, User.class}, operationType = UseCase.OperationType.MANIPULATION)
    private static class ChangeDocumentOwner {
    }

    @UseCase(boundary = UseCase.Boundary.INTERNAL, authorization = UseCase.Authorization.SCOPES,
            requirement = "index.rebuild")
    private static class RebuildIndex {
    }
}
