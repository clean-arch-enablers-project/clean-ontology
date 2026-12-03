package com.cae.clean_ontology;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declares a business entity's canonical concepts and the roles it plays.
 * Every business entity plays the {@link Role#RESOURCE} role and can also play the actor or owner role.
 * A representation can name multiple concepts.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface BusinessEntity {
    /**
     * Identifies the domain concepts represented by this type across subdomains.
     * @return the declared canonical names, or an empty array when none are declared
     */
    String[] canonicalNames() default {};

    /**
     * Supplies roles for the entity. The resource role applies to every declaration.
     * @return the specified roles, defaulting to {@link Role#RESOURCE}
     * @see BusinessEntities#rolesOf(Class)
     */
    Role[] roles() default {Role.RESOURCE};

    /** Describes how a business entity participates in actions and ownership. */
    enum Role {

        /** The entity can act upon resources. */
        ACTOR,

        /** The entity can be the target of an action. */
        RESOURCE,

        /** The entity owns resources. */
        OWNER
    }
}
