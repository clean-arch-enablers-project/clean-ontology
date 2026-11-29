package com.cae.clean_ontology;

import java.util.Arrays;
import java.util.List;

/** Inspects the ontology roles declared directly on a Java type. */
public final class Ontology {

    private Ontology() {
    }

    /**
     * {@return whether the type declares {@link BusinessEntity}}
     * @param type the Java type to inspect
     */
    public static boolean isBusinessEntity(Class<?> type) {
        return OntologyRole.BUSINESS_ENTITY.isDeclaredOn(type);
    }

    /**
     * {@return whether the type declares {@link UseCase}}
     * @param type the Java type to inspect
     */
    public static boolean isUseCase(Class<?> type) {
        return OntologyRole.USE_CASE.isDeclaredOn(type);
    }

    /**
     * {@return whether the type declares {@link Port}}
     * @param type the Java type to inspect
     */
    public static boolean isPort(Class<?> type) {
        return OntologyRole.PORT.isDeclaredOn(type);
    }

    /**
     * {@return whether the type declares {@link InboundDependency}}
     * @param type the Java type to inspect
     */
    public static boolean isInboundDependency(Class<?> type) {
        return OntologyRole.INBOUND_DEPENDENCY.isDeclaredOn(type);
    }

    /**
     * {@return whether the type declares {@link OutboundDependency}}
     * @param type the Java type to inspect
     */
    public static boolean isOutboundDependency(Class<?> type) {
        return OntologyRole.OUTBOUND_DEPENDENCY.isDeclaredOn(type);
    }

    /**
     * Lists all top-level ontology roles declared directly on the type in {@link OntologyRole} order.
     * @param type the Java type to inspect
     * @return an immutable list, empty when the type declares no ontology roles
     */
    public static List<OntologyRole> rolesOf(Class<?> type) {
        return Arrays.stream(OntologyRole.values())
                .filter(role -> role.isDeclaredOn(type))
                .toList();
    }
}
