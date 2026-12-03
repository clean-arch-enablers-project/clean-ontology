<p align="center">CAE Implementation</p>

---

<br>

### Clean Ontology for Java

Use Clean Ontology on Java 25 to mark business roles, use cases, ports, and application boundary components. The declarations are available through Java reflection so consumers can read them at runtime.

The examples use one document application with the declarations in the same Java package.

<br>

#### Add to your Java application

Add this dependency to the `<dependencies>` section of your application's `pom.xml`.

```xml
<dependency>
    <groupId>com.clean-arch-enablers</groupId>
    <artifactId>clean-ontology</artifactId>
    <version>1.0.0-RC3</version>
</dependency>
```

<br>

#### Mark business entities

Use `@BusinessEntity` to declare a type's [canonical names and domain roles](../../concept/README.md#business-entity-declarations). A workspace can own documents and can itself be the target of an action.

| Java API | Purpose |
| --- | --- |
| `canonicalNames()` | Name the domain concepts represented by this type. |
| `roles()` | Declare `BusinessEntity.Role.ACTOR` or `OWNER` as applicable. An explicit `RESOURCE` is also accepted. |

Both arrays can be omitted. Every `@BusinessEntity` is already a resource.

```java
import com.cae.clean_ontology.BusinessEntity;
import com.cae.clean_ontology.BusinessEntity.Role;

@BusinessEntity(canonicalNames = "User", roles = Role.ACTOR)
record User(String id) {}

@BusinessEntity(canonicalNames = "Workspace", roles = Role.OWNER)
record Workspace(String id) {}

@BusinessEntity(canonicalNames = "Document")
record Document(String id, String workspaceId, String title) {}
```

<br>

#### Declare use cases

Put `@UseCase` on the class that performs an [application capability](../../concept/README.md#use-case-declarations). Its `execute` method performs the work. The annotation describes the capability for consumers that check authorization or generate documentation.

| Java API | Purpose |
| --- | --- |
| `boundary()` | Use `UseCase.Boundary.INTERNAL` for internal workflows or `EDGE` for capabilities exposed to actors. |
| `authorization()` | Use `UseCase.Authorization.SCOPES` for internal use cases. Edge use cases can use `SCOPES` or role-based access control (`RBAC`). |
| `requirement()` | Supply a scope expression for `SCOPES` or a stable action identifier for `RBAC`. |
| `affectedOwnerTypes()` | Name the affected owner types with class literals for business entities that declare `BusinessEntity.Role.OWNER`. The default is an empty array. |
| `operationType()` | Declare `UseCase.OperationType.READ` or `MANIPULATION`. Omit it to leave the operation type `UNSPECIFIED`. |

`ViewDocument` declares a scope requirement. `RenameDocument` declares an action for RBAC. `RefreshDocumentIndex` is an internal use case that a listener can invoke when a document changes.

```java
import com.cae.clean_ontology.UseCase;
import java.util.Optional;

@UseCase(boundary = UseCase.Boundary.EDGE, authorization = UseCase.Authorization.SCOPES,
        requirement = "documents.read", affectedOwnerTypes = Workspace.class,
        operationType = UseCase.OperationType.READ)
class ViewDocument {
    private final DocumentStore documents;

    ViewDocument(DocumentStore documents) {
        this.documents = documents;
    }

    Optional<Document> execute(String documentId) {
        return this.documents.findById(documentId);
    }
}

@UseCase(boundary = UseCase.Boundary.EDGE, authorization = UseCase.Authorization.RBAC,
        requirement = "rename-document", affectedOwnerTypes = Workspace.class,
        operationType = UseCase.OperationType.MANIPULATION)
class RenameDocument {
    private final DocumentStore documents;

    RenameDocument(DocumentStore documents) {
        this.documents = documents;
    }

    boolean execute(String documentId, String title) {
        return this.documents.rename(documentId, title);
    }
}

@UseCase(boundary = UseCase.Boundary.INTERNAL, authorization = UseCase.Authorization.SCOPES,
        requirement = "documents.index.refresh", affectedOwnerTypes = Workspace.class,
        operationType = UseCase.OperationType.MANIPULATION)
class RefreshDocumentIndex {
    private final DocumentSearchIndex index;

    RefreshDocumentIndex(DocumentSearchIndex index) {
        this.index = index;
    }

    void execute(String documentId) {
        this.index.refresh(documentId);
    }
}
```

<br>

#### Mark inbound dependencies

An [inbound dependency](../../concept/README.md#inbound-and-outbound-component-declarations) receives work at the application boundary. This Spring MVC controller translates HTTP requests into calls to the use-case classes it receives through its constructor. [Spring MVC request mapping](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-requestmapping.html)

```java
import com.cae.clean_ontology.InboundDependency;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@InboundDependency
@RestController
@RequestMapping("/documents")
class DocumentController {
    private final ViewDocument viewDocument;
    private final RenameDocument renameDocument;

    DocumentController(ViewDocument viewDocument, RenameDocument renameDocument) {
        this.viewDocument = viewDocument;
        this.renameDocument = renameDocument;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Document> get(@PathVariable("id") String id) {
        return ResponseEntity.of(this.viewDocument.execute(id));
    }

    @PatchMapping("/{id}/title")
    public ResponseEntity<Void> rename(@PathVariable("id") String id, @RequestBody RenameDocumentRequest request) {
        if (this.renameDocument.execute(id, request.title())) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

record RenameDocumentRequest(String title) {}
```

An event listener is another inbound dependency. This listener passes the document ID from a Spring application event to the internal `RefreshDocumentIndex` use case. [Spring annotation-based event listeners](https://docs.spring.io/spring-framework/reference/core/beans/context-introduction.html#context-functionality-events-annotation)

```java
import com.cae.clean_ontology.InboundDependency;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@InboundDependency
@Component
class DocumentChangeListener {
    private final RefreshDocumentIndex refreshDocumentIndex;

    DocumentChangeListener(RefreshDocumentIndex refreshDocumentIndex) {
        this.refreshDocumentIndex = refreshDocumentIndex;
    }

    @EventListener
    public void onDocumentChanged(DocumentChanged event) {
        this.refreshDocumentIndex.execute(event.documentId());
    }
}

record DocumentChanged(String documentId) {}
```

<br>

#### Declare ports

Use `@Port` on a [dependency contract](../../concept/README.md#inbound-and-outbound-component-declarations). These interfaces express what the use-case classes need through application types. The required `necessityType` is either `PERSISTENCE_LAYER` or `EXTERNAL_SERVICE`.

```java
import com.cae.clean_ontology.Port;
import java.util.Optional;

@Port(necessityType = Port.NecessityType.PERSISTENCE_LAYER)
interface DocumentStore {
    Optional<Document> findById(String documentId);

    boolean rename(String documentId, String title);
}

@Port(necessityType = Port.NecessityType.EXTERNAL_SERVICE)
interface DocumentSearchIndex {
    void refresh(String documentId);
}
```

<br>

#### Mark outbound dependencies

Use `@OutboundDependency` on an [outbound adapter](../../concept/README.md#inbound-and-outbound-component-declarations). This JDBC adapter implements the `DocumentStore` port. It binds IDs and titles as query parameters and maps the result row to the application’s `Document`. [Spring JdbcClient](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/jdbc/core/simple/JdbcClient.html)

```java
import com.cae.clean_ontology.OutboundDependency;
import org.springframework.jdbc.core.simple.JdbcClient;
import java.util.Optional;

@OutboundDependency
class JdbcDocumentStore implements DocumentStore {
    private final JdbcClient jdbc;

    JdbcDocumentStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Document> findById(String documentId) {
        return this.jdbc.sql("select id, workspace_id, title from documents where id = :id")
                .param("id", documentId)
                .query((row, index) -> new Document(
                        row.getString("id"), row.getString("workspace_id"), row.getString("title")))
                .optional();
    }

    @Override
    public boolean rename(String documentId, String title) {
        return this.jdbc.sql("update documents set title = :title where id = :id")
                .param("id", documentId)
                .param("title", title)
                .update() > 0;
    }
}
```

<br>

#### Inspect the roles of a type

Pass a class, record, or interface to the inspection utilities. They read the annotations declared on that type. A class that implements a port can have its own role, such as outbound dependency, while the port role belongs to the annotated interface.

| Java API | Purpose |
| --- | --- |
| `Ontology.isBusinessEntity(Class<?>)`, `isUseCase(Class<?>)`, `isPort(Class<?>)`, `isInboundDependency(Class<?>)`, `isOutboundDependency(Class<?>)` | Check for the corresponding Clean Ontology annotation. |
| `Ontology.rolesOf(Class<?>)` | List the type's declared `OntologyRole` values. |
| `BusinessEntities.isActor(Class<?>)`, `isResource(Class<?>)`, `isOwner(Class<?>)` | Check the type's business entity roles. `isResource` is true for every `@BusinessEntity`. |
| `BusinessEntities.rolesOf(Class<?>)` | List the type's `BusinessEntity.Role` values, including the resource role. |

Both lists are immutable and are empty when there are no matching declarations.

```java
import com.cae.clean_ontology.BusinessEntities;
import com.cae.clean_ontology.Ontology;

void main() {
    System.out.println(Ontology.isUseCase(RenameDocument.class));       // true
    System.out.println(Ontology.isPort(DocumentStore.class));           // true
    System.out.println(Ontology.rolesOf(JdbcDocumentStore.class));      // [OUTBOUND_DEPENDENCY]
    System.out.println(Ontology.isBusinessEntity(Workspace.class));     // true
    System.out.println(BusinessEntities.isOwner(Workspace.class));      // true
    System.out.println(BusinessEntities.rolesOf(Workspace.class));      // [OWNER, RESOURCE]
}
```

<br>
<br>

---

<p align="center">clean software, made easy.</p>
