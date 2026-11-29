package com.cae.clean_ontology;

import java.lang.annotation.Annotation;

/** A top-level role declared by a Clean Ontology annotation. */
public enum OntologyRole {

    /** A type marked with {@link BusinessEntity}. */
    BUSINESS_ENTITY(BusinessEntity.class),

    /** A type marked with {@link UseCase}. */
    USE_CASE(UseCase.class),

    /** A type marked with {@link Port}. */
    PORT(Port.class),

    /** A type marked with {@link InboundDependency}. */
    INBOUND_DEPENDENCY(InboundDependency.class),

    /** A type marked with {@link OutboundDependency}. */
    OUTBOUND_DEPENDENCY(OutboundDependency.class);

    private final Class<? extends Annotation> annotation;

    OntologyRole(Class<? extends Annotation> annotation) {
        this.annotation = annotation;
    }

    boolean isDeclaredOn(Class<?> type) {
        return type.getDeclaredAnnotation(this.annotation) != null;
    }
}
