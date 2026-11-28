package com.cae.clean_ontology;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a dependency contract expressed in the terms of the use case that needs it.
 * An adapter marked with {@link OutboundDependency} can implement the contract and translate to the dependency's format.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Port {

    /** {@return the kind of dependency operation the use case needs} */
    NecessityType necessityType();

    /** Classifies the need expressed by a dependency contract. */
    enum NecessityType {

        /** The use case needs to read or write persistent data. */
        PERSISTENCE_LAYER,

        /** The use case needs an operation supplied by an external service. */
        EXTERNAL_SERVICE
    }
}
