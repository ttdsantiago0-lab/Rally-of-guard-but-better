package net.hfstack.rallyguard.contract;

import net.hfstack.rallyguard.compat.McaMobCompat;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.AbstractVillager;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** 2026-12-31: a guard gets a name of its own the day it is hired; "Guard" died and nobody noticed which one. */
public final class GuardNames {
    private static final String[] NAMES = {"Aldo", "Berta", "Ciro", "Dalia", "Efraín", "Fermina", "Gaspar", "Hilda", "Ismael", "Jacinta", "Lázaro", "Mara", "Nicanor", "Olga", "Porfirio", "Remedios",
            "Saúl", "Tomasa", "Ulises", "Vera", "Abel", "Amparo", "Baltasar", "Brígida", "Camilo", "Celia", "Dámaso", "Delfina", "Eladio", "Elvira", "Fabián", "Flora", "Genaro", "Gloria", "Hipólito", "Inés",
            "Jacobo", "Josefa", "Laureano", "Leonor", "Marcial", "Matilde", "Nazario", "Nieves", "Octavio", "Ofelia", "Plácido", "Petra", "Quirino", "Rosaura", "Rufino", "Sabina", "Santos", "Socorro",
            "Teodoro", "Trinidad", "Urbano", "Úrsula", "Valentín", "Violeta", "Wenceslao", "Yolanda", "Zacarías", "Zoila"};

    private GuardNames() {
    }

    /** The name MCA already shows for it, or one that no other guard of this owner has. */
    public static String pick(Entity guard, UUID owner) {
        List<AbstractVillager> face = guard.level().getEntitiesOfClass(AbstractVillager.class, guard.getBoundingBox().inflate(0.5D),
                v -> McaMobCompat.standIn(v) && v.distanceToSqr(guard) < 0.25D);
        if (!face.isEmpty()) return face.getFirst().getName().getString();
        Set<String> used = new HashSet<>();
        for (Entity e : guard.level().getEntitiesOfClass(LivingEntity.class, guard.getBoundingBox().inflate(96.0D), x -> x.hasCustomName() && GuardOwnership.isOwnedBy(x, owner))) used.add(e.getName().getString());
        for (int i = 0; i < 20; i++) {
            String n = NAMES[guard.level().random.nextInt(NAMES.length)];
            if (!used.contains(n)) return n;
        }
        return NAMES[guard.level().random.nextInt(NAMES.length)];
    }
}
