package com.cae.clean_ontology;

import java.lang.annotation.*;

/**
 * Declares the boundary, authorization requirement, and optional impact of an application use case.
 * Consumers validate the authorization choice against the declared boundary.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface UseCase {

    /** {@return the audience served by the use case} */
    Boundary boundary();

    /**
     * Selects how a consumer evaluates the authorization requirement.
     * @return the strategy, which must be {@link Authorization#SCOPES} for an internal use case
     */
    Authorization authorization();

    /**
     * Supplies the permission metadata for the selected strategy.
     * @return a scope expression for {@link Authorization#SCOPES} or a stable action identifier
     * for {@link Authorization#RBAC}
     */
    String requirement();

    /**
     * Identifies the kinds of owners whose resources the use case concerns.
     * @return business entity types with the {@link BusinessEntity.Role#OWNER} role, or an empty array
     * when none are declared
     */
    Class<?>[] affectedOwnerTypes() default {};

    /** {@return the use case's declared operation type} */
    OperationType operationType() default OperationType.UNSPECIFIED;

    /** Identifies the audience served by a use case. */
    enum Boundary {

        /** Serves internal application mechanics, such as event-driven synchronization. */
        INTERNAL,

        /** Exposes a capability to actors at the application boundary. */
        EDGE
    }

    /** Defines how a consumer interprets the authorization requirement. */
    enum Authorization {

        /** Evaluate the declared expression against the actor's scopes. */
        SCOPES,

        /** Use role-based access control to evaluate the action identifier against the actor's assigned role policies. */
        RBAC
    }

    /** Describes how a use case interacts with the information it concerns. */
    enum OperationType {

        /** The declaration supplies no operation type. */
        UNSPECIFIED,

        /** The operation reads information. */
        READ,

        /** The operation creates, modifies, or deletes information. */
        MANIPULATION
    }
}
