package com.cae.clean_ontology;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declares a business entity's canonical concepts and the roles it plays.
 * A representation can name multiple concepts and play multiple roles.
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

    /** {@return the roles played by the entity, or an empty array when none are declared} */
    Role[] roles() default {};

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
