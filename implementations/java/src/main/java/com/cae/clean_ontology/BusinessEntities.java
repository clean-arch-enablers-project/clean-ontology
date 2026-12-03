package com.cae.clean_ontology;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/** Inspects the domain roles of types declared with {@link BusinessEntity}. */
public final class BusinessEntities {

    private BusinessEntities() {
    }

    /**
     * {@return whether the entity declares the {@link BusinessEntity.Role#ACTOR} role}
     * @param type the Java type to inspect
     */
    public static boolean isActor(Class<?> type) {
        return rolesOf(type).contains(BusinessEntity.Role.ACTOR);
    }

    /**
     * {@return whether the type is a business entity and therefore a resource}
     * @param type the Java type to inspect
     */
    public static boolean isResource(Class<?> type) {
        return Ontology.isBusinessEntity(type);
    }

    /**
     * {@return whether the entity declares the {@link BusinessEntity.Role#OWNER} role}
     * @param type the Java type to inspect
     */
    public static boolean isOwner(Class<?> type) {
        return rolesOf(type).contains(BusinessEntity.Role.OWNER);
    }

    /**
     * Lists roles in declaration order, adding the resource role at the end when omitted.
     * @param type the Java type to inspect
     * @return an immutable list of distinct roles, empty when the type has no business entity declaration
     */
    public static List<BusinessEntity.Role> rolesOf(Class<?> type) {
        return Optional.ofNullable(type.getDeclaredAnnotation(BusinessEntity.class))
                .map(entity -> Stream.concat(Arrays.stream(entity.roles()), Stream.of(BusinessEntity.Role.RESOURCE))
                        .distinct()
                        .toList())
                .orElseGet(List::of);
    }
}
