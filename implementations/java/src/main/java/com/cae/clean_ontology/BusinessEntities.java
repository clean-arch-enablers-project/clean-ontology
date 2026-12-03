package com.cae.clean_ontology;

import java.util.List;
import java.util.Optional;

/** Inspects the domain roles declared directly by a {@link BusinessEntity} type. */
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
     * {@return whether the entity declares the {@link BusinessEntity.Role#RESOURCE} role}
     * @param type the Java type to inspect
     */
    public static boolean isResource(Class<?> type) {
        return rolesOf(type).contains(BusinessEntity.Role.RESOURCE);
    }

    /**
     * {@return whether the entity declares the {@link BusinessEntity.Role#OWNER} role}
     * @param type the Java type to inspect
     */
    public static boolean isOwner(Class<?> type) {
        return rolesOf(type).contains(BusinessEntity.Role.OWNER);
    }

    /**
     * Lists the roles in the order specified by {@link BusinessEntity#roles()}.
     * @param type the Java type to inspect
     * @return an immutable list, empty when the type declares no business entity roles
     */
    public static List<BusinessEntity.Role> rolesOf(Class<?> type) {
        return Optional.ofNullable(type.getDeclaredAnnotation(BusinessEntity.class))
                .map(entity -> List.of(entity.roles()))
                .orElseGet(List::of);
    }
}
