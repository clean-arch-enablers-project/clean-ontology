<p align="center">CAE Implementation</p>

---

<br>

### Clean Ontology for Java

Use Clean Ontology on Java 25 to mark business roles, use cases, ports, and application boundary components. The declarations are available through Java reflection so consumers can read them at runtime.

<br>

#### Add to your Java application

Add this dependency to the `<dependencies>` section of your application's `pom.xml`.

```xml
<dependency>
    <groupId>com.clean-arch-enablers</groupId>
    <artifactId>clean-ontology</artifactId>
    <version>1.0.0-RC1</version>
</dependency>
```

<br>

#### Mark entities, ports, and boundary components

[Business entity declarations](../../concept/README.md#business-entity-declarations) identify canonical concepts and the roles their Java types play. A type can have several roles. [Component declarations](../../concept/README.md#inbound-and-outbound-component-declarations) identify how a component interacts with the application boundary.

| Java annotation | Purpose |
| --- | --- |
| `@BusinessEntity(canonicalNames = ..., roles = ...)` | Mark a business entity and declare its canonical names and roles. Both arrays are optional. |
| `@InboundDependency` | Mark a component that receives a request or event. |
| `@OutboundDependency` | Mark a component that connects application work to a dependency. |
| `@Port(necessityType = ...)` | Mark a [dependency contract](../../concept/README.md#inbound-and-outbound-component-declarations) and declare whether the use case needs a `PERSISTENCE_LAYER` or an `EXTERNAL_SERVICE`. |

Use `BusinessEntity.Role.ACTOR` for an entity that can act, `RESOURCE` for an entity that can be acted upon, and `OWNER` for an entity that owns resources.

<br>

#### Declare use cases

Apply `@UseCase` to a type or method to provide its [use-case declaration](../../concept/README.md#use-case-declarations). Consumers read the same annotation for both boundaries and validate the authorization strategy against the boundary.

| Java API | Purpose |
| --- | --- |
| `boundary()` | Use `UseCase.Boundary.INTERNAL` for internal workflows or `EDGE` for capabilities exposed to actors. |
| `authorization()` | Use `UseCase.Authorization.SCOPES` for internal use cases. Edge use cases can use `SCOPES` or role-based access control (`RBAC`). |
| `requirement()` | Supply a scope expression for `SCOPES` or a stable action identifier for `RBAC`. |
| `affectedOwnerTypes()` | Name the affected owner types with class literals for business entities that declare `BusinessEntity.Role.OWNER`. The default is an empty array. |
| `operationType()` | Declare `UseCase.OperationType.READ` or `MANIPULATION`. Omit it to leave the operation type `UNSPECIFIED`. |

In this example, membership synchronization is internal. The edge use cases declare scopes for viewing documents and RBAC for editing them. All three concern workspace-owned resources.

```java
import com.cae.clean_ontology.BusinessEntity;
import com.cae.clean_ontology.InboundDependency;
import com.cae.clean_ontology.OutboundDependency;
import com.cae.clean_ontology.Port;
import com.cae.clean_ontology.UseCase;
import java.util.Map;
import java.util.function.Function;

@BusinessEntity(canonicalNames = "User", roles = BusinessEntity.Role.ACTOR)
record User(String id) {}

@BusinessEntity(canonicalNames = "Workspace", roles = {BusinessEntity.Role.RESOURCE, BusinessEntity.Role.OWNER})
record Workspace(String id) {}

@BusinessEntity(canonicalNames = "Document", roles = BusinessEntity.Role.RESOURCE)
record Document(String id) {}

@InboundDependency
class MembershipListener {
    @UseCase(boundary = UseCase.Boundary.INTERNAL, authorization = UseCase.Authorization.SCOPES,
            requirement = "membership.sync",
            affectedOwnerTypes = Workspace.class, operationType = UseCase.OperationType.MANIPULATION)
    void synchronizeMembership() {
    }
}

@InboundDependency
record DocumentEndpoint(ViewDocument viewDocument) {
    Document getDocument(String id) {
        return this.viewDocument.execute(id);
    }
}

@UseCase(boundary = UseCase.Boundary.EDGE, authorization = UseCase.Authorization.SCOPES,
        requirement = "documents.read",
        affectedOwnerTypes = Workspace.class, operationType = UseCase.OperationType.READ)
record ViewDocument(DocumentStore store) {
    Document execute(String id) {
        return this.store.find(id);
    }
}

@UseCase(boundary = UseCase.Boundary.EDGE, authorization = UseCase.Authorization.RBAC,
        requirement = "edit-document",
        affectedOwnerTypes = Workspace.class, operationType = UseCase.OperationType.MANIPULATION)
class EditDocument {
}

@Port(necessityType = Port.NecessityType.PERSISTENCE_LAYER)
interface DocumentStore {
    Document find(String id);
}

@Port(necessityType = Port.NecessityType.EXTERNAL_SERVICE)
interface DocumentNotifications {
    void documentChanged(String id);
}

record DocumentRow(String key) {}

@OutboundDependency
record DocumentStoreAdapter(Function<String, DocumentRow> readRow) implements DocumentStore {
    @Override
    public Document find(String id) {
        var row = this.readRow.apply(id);
        return new Document(row.key());
    }
}

void main() {
    var declaration = EditDocument.class.getDeclaredAnnotation(UseCase.class);
    System.out.println(declaration.boundary());
    System.out.println(declaration.authorization());
    System.out.println(declaration.requirement());
    System.out.println(declaration.affectedOwnerTypes()[0].getSimpleName());

    var rows = Map.of("document-42", new DocumentRow("document-42"));
    DocumentStore store = new DocumentStoreAdapter(rows::get);
    var endpoint = new DocumentEndpoint(new ViewDocument(store));
    System.out.println(endpoint.getDocument("document-42").id());
}
```

The example prints `EDGE`, `RBAC`, `edit-document`, `Workspace`, and `document-42` on separate lines. The inbound endpoint invokes `ViewDocument`, which reads through the persistence port `DocumentStore`. The outbound adapter translates the dependency's `DocumentRow` into a `Document`. The separate `DocumentNotifications` port declares an external service operation.

<br>
<br>

---

<p align="center">clean software, made easy.</p>
