package cl.bernimod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.level.Level;

/** Hereda del Warden: oscuridad, olfato, vibraciones, golpes y estallido sónico. */
public class Berni extends Warden {
    private boolean registrado;
    private int distraidoHasta;

    public Berni(EntityType<? extends Berni> tipo, Level nivel) {
        super(tipo, nivel);
    }

    public static AttributeSupplier.Builder atributos() {
        return Warden.createAttributes()
                .add(Attributes.MAX_HEALTH, 90.0)   // 45 corazones
                .add(Attributes.ARMOR, 0.0);
    }

    @Override
    protected void customServerAiStep() {
        // Nunca se entierra
        getBrain().setMemoryWithExpiry(MemoryModuleType.DIG_COOLDOWN, Unit.INSTANCE, 1200L);
        // Su objetivo principal es la aliada, salvo que un jugador lo distraiga a golpes
        if (tickCount % 20 == 0 && tickCount >= distraidoHasta) {
            var ninas = level().getEntitiesOfClass(Aliada.class, getBoundingBox().inflate(32), x -> x.isAlive());
            if (!ninas.isEmpty()) {
                Aliada nina = ninas.get(0);
                increaseAngerAt(nina, 150, false);
                if (getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null) != nina) {
                    setAttackTarget(nina);
                }
            }
        }
        super.customServerAiStep();
    }

    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        boolean herido = super.hurt(fuente, dano);
        if (herido && !level().isClientSide() && fuente.getEntity() instanceof Player p
                && !p.isCreative() && !p.isSpectator()) {
            distraidoHasta = tickCount + 160;
            increaseAngerAt(p, 150, false);
            setAttackTarget(p);
        }
        return herido;
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof net.minecraft.server.level.ServerLevel mundo
                && (!registrado || tickCount % 20 == 0)) {
            Datos d = Datos.de(mundo);
            if (d.bernis.contains(getUUID())) {
                registrado = true;
            } else if (!registrado) {
                // Aparecido con /summon: también cuenta para el máximo de tres
                d.bernis.add(getUUID());
                while (d.bernis.size() > Config.MAX_BERNIS) d.bernis.remove(1);
                d.setDirty();
                registrado = true;
            } else {
                discard();   // fue reemplazado por el cuarto
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putBoolean("registrado", registrado);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        registrado = t.getBoolean("registrado");
    }

    @Override
    public void die(DamageSource fuente) {
        super.die(fuente);
        if (level() instanceof net.minecraft.server.level.ServerLevel mundo) {
            Datos d = Datos.de(mundo);
            d.bernis.remove(getUUID());
            d.setDirty();
            if (fuente.getEntity() instanceof Player p) {
                Escolta.comentar(mundo.getServer(), "¡Lo venciste, " + p.getName().getString() + "-chan! ¡Eres genial!");
            }
        }
    }

    @Override
    public boolean canTargetEntity(Entity objetivo) {
        if (objetivo instanceof Berni || objetivo instanceof Sofideb) return false;
        return super.canTargetEntity(objetivo);
    }

    @Override
    public boolean removeWhenFarAway(double distancia) {
        return false;
    }
}
