package cl.bernimod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class Sofideb extends Monster {
    private static final String[] FRASES = {
            "¡No te saldrás con la tuya!",
            "¡Por el poder del departamento de MAT!",
            "¿Y el procedimiento? ¡Sin desarrollo no hay puntaje!",
            "¡Esto entra en la prueba!",
            "¡Guarden los celulares!",
            "¡La calculadora no te salvará!",
            "Despeja X... ¡si puedes!",
            "¡Tu probabilidad de ganar tiende a cero!",
            "¡Nos vemos en la recuperativa!"
    };
    private enum Ataque { PI, PITAGORAS, SENO, FIBONACCI, RAIZ, EXAMEN }

    private final ServerBossEvent barra = new ServerBossEvent(
            Component.literal("§d§lSOFIDEB §7- Jefa del Departamento de MAT"),
            BossEvent.BossBarColor.PINK, BossEvent.BossBarOverlay.NOTCHED_20);
    private static final EntityDataAccessor<Boolean> COMBATE =
            SynchedEntityData.defineId(Sofideb.class, EntityDataSerializers.BOOLEAN);
    private boolean saludo;
    private int intro;
    private BlockPos casa;
    private Ataque ataque;
    private int paso;
    private int espera = 80;
    private int siguiente;
    private int frase = 100;
    private int respuesta;
    private Vec3 origen = Vec3.ZERO;
    private Vec3 destino = Vec3.ZERO;

    public Sofideb(EntityType<? extends Sofideb> tipo, Level nivel) {
        super(tipo, nivel);
        xpReward = 500;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 200.0)          // igual que la dragona
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 10.0)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 16f));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, Aliada.class));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    public void setCasa(BlockPos pos) {
        casa = pos;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(COMBATE, false);
    }

    /** Para que el cliente sepa cuándo poner la música. */
    public boolean enBatalla() {
        return entityData.get(COMBATE);
    }

    public boolean enCombate() {
        return getTarget() != null && getTarget().isAlive();
    }

    private List<LivingEntity> cercanos(double radio) {
        List<LivingEntity> lista = new ArrayList<>(((ServerLevel) level()).players().stream()
                .filter(p -> p.isAlive() && !p.isSpectator() && !p.isCreative() && distanceTo(p) <= radio)
                .toList());
        lista.addAll(level().getEntitiesOfClass(Aliada.class, getBoundingBox().inflate(radio), a -> a.isAlive()));
        return lista;
    }

    private void decir(String texto) {
        for (ServerPlayer p : ((ServerLevel) level()).players()) {
            if (distanceTo(p) <= 64) p.sendSystemMessage(Component.literal("§d<SOFIDEB> §f" + texto));
        }
    }

    private void particula(ParticleOptions tipo, Vec3 p) {
        ((ServerLevel) level()).sendParticles(tipo, p.x, p.y, p.z, 1, 0, 0, 0, 0);
    }

    private void herir(LivingEntity p, float dano) {
        p.hurt(damageSources().indirectMagic(this, this), dano);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        barra.setProgress(getHealth() / getMaxHealth());

        // No se escapa de su mansión
        if (casa != null && blockPosition().distSqr(casa) > 22 * 22) {
            teleportTo(casa.getX() + 0.5, casa.getY(), casa.getZ() + 0.5);
        }
        if (!enCombate()) {
            ataque = null;
            entityData.set(COMBATE, false);
            return;
        }
        if (!saludo && getTarget() instanceof Player) {
            saludo = true;
            intro = 70;
            for (ServerPlayer p : ((ServerLevel) level()).players()) {
                if (distanceTo(p) <= 64) p.playNotifySound(BerniMod.DUDAS, SoundSource.HOSTILE, 4f, 1f);
            }
            decir("§l¿DUDAS? ¿PREGUNTAS? ¡ALÓ!");
        }
        if (intro > 0) {
            intro--;
            getNavigation().stop();
            return;
        }
        entityData.set(COMBATE, true);
        if (--frase <= 0) {
            decir(FRASES[random.nextInt(FRASES.length)]);
            frase = 160 + random.nextInt(140);
        }
        if (ataque == null) {
            if (--espera <= 0) empezar();
        } else {
            seguir();
            paso++;
        }
    }

    private void empezar() {
        ataque = Ataque.values()[siguiente++ % Ataque.values().length];
        paso = 0;
        origen = position().add(0, 0.3, 0);
        destino = getTarget().position().add(0, 0.3, 0);
        String nombre = switch (ataque) {
            case PI -> "§bÁREA DEL CÍRCULO: π·r²  §7(¡salta la onda!)";
            case PITAGORAS -> "§eTEOREMA DE PITÁGORAS  §7(¡aléjate de las líneas!)";
            case SENO -> "§aFUNCIÓN SENO  §7(¡muévete hacia un lado!)";
            case FIBONACCI -> "§6ESPIRAL DE FIBONACCI";
            case RAIZ -> "§5¡RAÍZ CUADRADA!";
            case EXAMEN -> "§c§l¡EXAMEN SORPRESA!";
        };
        for (LivingEntity p : cercanos(40)) {
            if (p instanceof ServerPlayer s) s.displayClientMessage(Component.literal(nombre), true);
        }
        playSound(SoundEvents.EVOKER_PREPARE_ATTACK, 2f, 1f);
        if (ataque == Ataque.EXAMEN) {
            int a = 3 + random.nextInt(10), b = 3 + random.nextInt(10), c = 1 + random.nextInt(20);
            respuesta = a * b + c;
            decir("§e¡Escriban en el chat! ¿Cuánto es " + a + " × " + b + " + " + c + "? Tienen 15 segundos.");
        }
    }

    private void terminar() {
        ataque = null;
        // Bajo la mitad de la vida ataca mucho más seguido
        espera = getHealth() < getMaxHealth() / 2 ? 30 : 70;
    }

    private void seguir() {
        switch (ataque) {
            case PI -> {
                if (paso < 20) return;
                double r = (paso - 20) * 0.5;
                for (int i = 0; i < 80; i++) {
                    double a = i * Math.PI * 2 / 80;
                    particula(ParticleTypes.END_ROD, origen.add(Math.cos(a) * r, 0, Math.sin(a) * r));
                }
                for (LivingEntity p : cercanos(20)) {
                    double d = Math.hypot(p.getX() - origen.x, p.getZ() - origen.z);
                    if (Math.abs(d - r) < 0.6 && p.onGround()) {
                        herir(p, 8);
                        p.knockback(1.0, origen.x - p.getX(), origen.z - p.getZ());
                        p.hurtMarked = true;
                    }
                }
                if (r >= 16) terminar();
            }
            case PITAGORAS -> {
                Vec3 esquina = new Vec3(destino.x, origen.y, origen.z);
                Vec3[][] lados = {{origen, esquina}, {esquina, destino}, {destino, origen}};
                for (Vec3[] lado : lados) {
                    for (int i = 0; i <= 24; i++) {
                        Vec3 punto = lado[0].lerp(lado[1], i / 24.0);
                        if (paso % 4 == 0) particula(ParticleTypes.ELECTRIC_SPARK, punto);
                        if (paso == 30) {
                            particula(ParticleTypes.EXPLOSION, punto);
                            for (LivingEntity p : cercanos(30)) {
                                if (p.position().distanceTo(punto) < 1.5) herir(p, 12);
                            }
                        }
                    }
                }
                if (paso >= 30) {
                    playSound(SoundEvents.GENERIC_EXPLODE.value(), 2f, 1.2f);
                    terminar();
                }
            }
            case SENO -> {
                if (paso < 15) return;
                Vec3 dir = destino.subtract(origen).multiply(1, 0, 1).normalize();
                Vec3 lado = new Vec3(-dir.z, 0, dir.x);
                double x = (paso - 15) * 0.6;
                Vec3 punto = origen.add(dir.scale(x)).add(lado.scale(Math.sin(x) * 2.5));
                for (int i = 0; i < 6; i++) particula(ParticleTypes.FLAME, punto.add(0, i * 0.2, 0));
                for (LivingEntity p : cercanos(30)) {
                    if (p.position().distanceTo(punto) < 1.6) {
                        herir(p, 8);
                        if (!(p instanceof Aliada)) p.igniteForSeconds(3);
                    }
                }
                if (x >= 22) terminar();
            }
            case FIBONACCI -> {
                double giro = paso * 0.15;
                double r = 0.6 * Math.pow(1.618, giro / (Math.PI / 2));
                for (int brazo = 0; brazo < 3; brazo++) {
                    double a = giro + brazo * Math.PI * 2 / 3;
                    Vec3 punto = origen.add(Math.cos(a) * r, 0.5, Math.sin(a) * r);
                    particula(ParticleTypes.WITCH, punto);
                    particula(ParticleTypes.ENCHANTED_HIT, punto);
                    for (LivingEntity p : cercanos(30)) {
                        if (p.position().add(0, 0.5, 0).distanceTo(punto) < 1.4) herir(p, 7);
                    }
                }
                if (r > 18) terminar();
            }
            case RAIZ -> {
                if (paso == 20) {
                    for (LivingEntity p : cercanos(16)) {
                        p.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 40, 1), this);
                        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1), this);
                        herir(p, (float) Math.sqrt(p.getHealth()));
                    }
                }
                if (paso >= 40) terminar();
            }
            case EXAMEN -> {
                for (int i = 0; i < 3; i++) {
                    particula(ParticleTypes.ENCHANT, position().add(random.nextGaussian(), 2.5, random.nextGaussian()));
                }
                if (paso >= 300) {
                    decir("¡Se acabó el tiempo! La respuesta era " + respuesta + ". ¡Tienes un 1.0!");
                    for (LivingEntity p : cercanos(30)) herir(p, 10);
                    terminar();
                }
            }
        }
    }

    /** Se llama con cada mensaje de chat. Responder bien el examen daña a la jefa. */
    public static void responder(ServerPlayer p, String texto) {
        for (Sofideb s : p.serverLevel().getEntities(BerniMod.SOFIDEB, e -> e.isAlive())) {
            if (s.ataque == Ataque.EXAMEN && s.distanceTo(p) <= 40
                    && texto.trim().equals(String.valueOf(s.respuesta))) {
                p.server.execute(() -> {
                    if (s.ataque != Ataque.EXAMEN) return;
                    s.decir("¡¿Correcto?! ¡Imposible!");
                    s.hurt(s.damageSources().playerAttack(p), 20);
                    s.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 3));
                    s.terminar();
                });
            }
        }
    }

    @Override
    public void die(DamageSource fuente) {
        super.die(fuente);
        if (level() instanceof ServerLevel mundo) {
            decir("No... puede ser... me despejaron...");
            barra.removeAllPlayers();
            mundo.playSound(null, blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 3f, 1f);
            Aventura.victoria(mundo, blockPosition());
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer p) {
        super.startSeenByPlayer(p);
        barra.addPlayer(p);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer p) {
        super.stopSeenByPlayer(p);
        barra.removePlayer(p);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        if (casa != null) t.putLong("casa", casa.asLong());
        t.putBoolean("saludo", saludo);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        if (t.contains("casa")) casa = BlockPos.of(t.getLong("casa"));
        saludo = t.getBoolean("saludo");
    }

    @Override
    public boolean removeWhenFarAway(double distancia) {
        return false;
    }
}
