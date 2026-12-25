package sid.base.gameasset;

import com.lowdragmc.lowdraglib2.networking.rpc.RPCPacket;
import com.lowdragmc.lowdraglib2.networking.rpc.RPCPacketDistributor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import sid.base.gameasset.animations.CustomSynchedAnimationVariablekeys;
import sid.base.network.RPC.RpcPacketIds;
import yesman.epicfight.api.animation.Joint;
import yesman.epicfight.api.animation.Pose;
import yesman.epicfight.api.animation.property.AnimationEvent;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.api.utils.math.Vec3f;
import yesman.epicfight.registry.entries.EpicFightParticles;
import yesman.epicfight.registry.entries.EpicFightSounds;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.EntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import sid.base.particle.t0001Particles;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;
import yesman.epicfight.world.damagesource.EpicFightDamageSource;
import yesman.epicfight.world.damagesource.EpicFightDamageSources;

import java.util.Optional;

//its a big jungle

public class ReusableEventsAndUtils {


    /// made for converting photon fx time gotten from delay-testing fx in minecraft to anim time
    public static float getAnimTimeFromTickTime(int ticks) {
        return (float) ticks / 20;
    }

    /// assumes animation to be at 60 frames per second
    public static float getAnimTimeFromFrame(int frame) {
        return (float) frame / 60;
    }


    public static void sendBypassedChatMessage(EntityPatch<?> entityPatch, String words){
        if(entityPatch.getLevel().isClientSide){
            RPCPacketDistributor.rpcToServer(RpcPacketIds.SEND_BYPASS_CHAT_MESSAGE_LOCAL_CLIENT.id, words);
        } else {
            BypassedChat(entityPatch, words);
        }
    }

    public static void BypassedChat(EntityPatch<?> entityPatch, String words) {
        try {
            ServerLevel level = (ServerLevel) entityPatch.getLevel();
            if (level == null) return;

            LivingEntity sender = (LivingEntity) entityPatch.getOriginal();

            Component message = Component.literal(sender.getScoreboardName() + ": " + words);

            Vec3 senderPos = sender.position();

            AABB searchBox = AABB.ofSize(senderPos, 10, 10, 10);

            for (Player player : level.getNearbyPlayers(TargetingConditions.forNonCombat(), sender, searchBox)) {
                if (!player.equals(sender)) {
                    player.sendSystemMessage(message);
                }
            }
            sender.sendSystemMessage(message);
        } catch (Exception ignored) {
        }
    }

    public static final AnimationEvent.E0 AFTER_IMAGE = (entitypatch, self, params) -> {
        LivingEntity entity = entitypatch.getOriginal();
        entity.level().addParticle(
                EpicFightParticles.WHITE_AFTERIMAGE.get(),
                entity.getX(),
                entity.getY(),
                entity.getZ(),
                Double.longBitsToDouble(entity.getId()),
                0,
                0
        );
    };

    //we use custom afterimage because a lot of normal epicfight afterimages in short time will crash my fucking pc and probably yours too

    public static final AnimationEvent.E0 FASTER_AFTERIMAGE = (entitypatch, self, params) -> {
        LivingEntity entity = entitypatch.getOriginal();

        Particle particle = Minecraft.getInstance().particleEngine.createParticle(
                t0001Particles.TEX_AFTERIMAGE.get(),
                entity.getX(),
                entity.getY(),
                entity.getZ(),
                Double.longBitsToDouble(entity.getId()),
                0,
                0
        );

        if (particle != null) {
            particle.setLifetime(9);
        }

    };


    /// A CustomSynchedAnimationVariablekeys.KILLER_ENTITY Needs to be manually put by the dev somehow as I did in fang counter skill for this to properly work
    public static final AnimationEvent.E1<Boolean> KillandCredit = ((e, s, p) -> {

        Optional<Integer> killerId = e.getAnimator().getVariables().get(CustomSynchedAnimationVariablekeys.KILLER_ENTITY.get(), s.get().getRealAnimation());
        if (killerId.isEmpty() || !p.first()) {//
            return;
        }
        Entity attackerEntity = e.getLevel().getEntity(killerId.get());
        if (!(attackerEntity instanceof LivingEntity attacker)) {
            return;
        }
        LivingEntity target = e.getOriginal();
        if (target.level().isClientSide()) {
            return;
        }
        if (!target.isAlive()) {
            return;
        }

        float damage = target.getMaxHealth() * 12.0F;
        MinecraftServer server = target.getServer();
        if (server == null) return;

        server.execute(() -> {

            if (!target.isAlive()) return;

            if (attacker instanceof ServerPlayer player) {
                player.displayClientMessage(Component.literal("End Event fired at Tick: " + server.getTickCount()),false);
                EpicFightDamageSource source = EpicFightDamageSources.playerAttack(player);
                // source.addRuntimeTag(ExtraSpecialDamageTypeTags.SPECIAL_EXECUTION_FINISHER);
               //source.addRuntimeTag(DamageTypeTags.BYPASSES_INVULNERABILITY);
                target.hurt(source, damage);
            } else {
                EpicFightDamageSource source = EpicFightDamageSources.mobAttack(attacker);
                target.hurt(source, damage);
            }
        });
    });


    public static final AnimationEvent.E1<Boolean> killIfHealthTooLowAndCredit = ((e, s, p) -> {


        Optional<Integer> killerId = e.getAnimator().getVariables().get(CustomSynchedAnimationVariablekeys.KILLER_ENTITY.get(), s.get().getRealAnimation());

        if (killerId.isEmpty() || !p.first()) {
            return;
        }

        Entity attackerEntity = e.getLevel().getEntity(killerId.get());
        if (!(attackerEntity instanceof LivingEntity attacker)) {
            return;
        }
        LivingEntity target = e.getOriginal();
        if (target.level().isClientSide()) {
            return;
        }
        if (!target.isAlive()) {
            return;
        }
        if (target.getPersistentData().getBoolean("execution_complete")) {
            return;
        }

        target.getPersistentData().putBoolean("execution_complete", true);

        float damage = target.getMaxHealth() * 6.0F;

        MinecraftServer server = target.getServer();

        if (server == null) {
            return;
        }

        server.execute(() -> {
            if (!target.isAlive() || target.getHealth() <= (target.getMaxHealth() * 0.2f)) return;
            if (attacker instanceof ServerPlayer player) {
                EpicFightDamageSource source = EpicFightDamageSources.playerAttack(player);
                //source.addRuntimeTag(ExtraSpecialDamageTypeTags.SPECIAL_EXECUTION_FINISHER);
                target.hurt(source, damage);
            } else {
                EpicFightDamageSource source = EpicFightDamageSources.mobAttack(attacker);
                //source.addRuntimeTag(ExtraSpecialDamageTypeTags.SPECIAL_EXECUTION_FINISHER);
                target.hurt(source, damage);
            }
        });

    });


    public static final AnimationEvent.E0 modifyLivingMotionModifierByItem = ((e, s, p) -> {

        if (e instanceof ServerPlayerPatch serverPlayerPatch) {
            serverPlayerPatch.modifyLivingMotionByCurrentItem(false);
        }

    });


    // most of the entityfx code is removed because they keep crashing in dedicated server and i thought its not a big deal

    /**
     * thanks to yonchi for this code  😉
     */
    public static class JointTrack {
        public static Vec3 getJointWithTranslation(LocalPlayer renderer, Entity ent, Vec3f translation, Joint joint) {
            if (renderer != null && ent != null && translation != null) {
                if (renderer.level().isClientSide) {
                    LivingEntityPatch<?> entitypatch = EpicFightCapabilities.getEntityPatch(ent, LivingEntityPatch.class);
                    if (entitypatch != null) {
                        float interpolation = 0.0F;
                        OpenMatrix4f transformMatrix;
                        transformMatrix = entitypatch.getArmature().getBoundTransformFor(entitypatch.getAnimator().getPose(interpolation), joint);
                        transformMatrix.translate(translation);
                        OpenMatrix4f.mul((new OpenMatrix4f()).rotate(-((float) Math.toRadians(entitypatch.getOriginal().yBodyRotO + 180.0F)), new Vec3f(0.0F, 1.0F, 0.0F)), transformMatrix, transformMatrix);
                        return new Vec3(
                                (double) transformMatrix.m30 + (entitypatch.getOriginal()).getX(),
                                (double) transformMatrix.m31 + ((entitypatch.getOriginal()).getY() + (ent.getBbHeight() / 1.8) - 1),
                                (double) transformMatrix.m32 + (entitypatch.getOriginal()).getZ()
                        );
                    }
                }
            }
            return null;
        }

        public static Quaternionf getJointRotationInTime(LivingEntity entity, Joint joint, float partialTicks) {

            LivingEntityPatch<?> patch = EpicFightCapabilities.getEntityPatch(entity, LivingEntityPatch.class);

            Pose pose = patch.getAnimator().getPose(partialTicks);
            Vec3 pos = patch.getOriginal().getPosition(partialTicks);

            OpenMatrix4f worldModelTf = OpenMatrix4f
                    .createTranslation((float) pos.x, (float) pos.y, (float) pos.z)
                    .rotateDeg(180.0F, Vec3f.Y_AXIS)
                    .mulBack(patch.getModelMatrix(partialTicks));

            OpenMatrix4f jointTf = patch.getArmature()
                    .getBoundTransformFor(pose, joint).mulFront(worldModelTf);

            Matrix4f jomlMatrix = new Matrix4f(
                    jointTf.m00, jointTf.m01, jointTf.m02, jointTf.m03,
                    jointTf.m10, jointTf.m11, jointTf.m12, jointTf.m13,
                    jointTf.m20, jointTf.m21, jointTf.m22, jointTf.m23,
                    jointTf.m30, jointTf.m31, jointTf.m32, jointTf.m33
            );
            return new Quaternionf().setFromUnnormalized(jomlMatrix);
        }


        public static Vec3 getjointpos(LivingEntity entity, Joint joint, Vec3f translation) {
            LivingEntityPatch<?> entitypatch = EpicFightCapabilities.getEntityPatch(entity, LivingEntityPatch.class);
            if (entitypatch != null) {
                OpenMatrix4f transformMatrix = entitypatch.getArmature().getBoundTransformFor(entitypatch.getAnimator().getPose(0.0F), joint);
                transformMatrix.translate(translation);
                OpenMatrix4f.mul((new OpenMatrix4f()).rotate(-((float) Math.toRadians(entitypatch.getOriginal().yBodyRotO + 180.0F)), new Vec3f(0.0F, 1.0F, 0.0F)), transformMatrix, transformMatrix);
                return new Vec3(
                        (double) transformMatrix.m30 + (entitypatch.getOriginal()).getX(),
                        (double) transformMatrix.m31 + ((entitypatch.getOriginal()).getY() + (entity.getBbHeight() / 1.8) - 1),
                        (double) transformMatrix.m32 + (entitypatch.getOriginal()).getZ()
                );
            }
            return null;
        }
    }

    /**
     * replaces item with another item on breakage, for now handle the detection of item breakage on your own
     *
     * @param entity     if you don't know this uninstall rn!!$
     * @param itemStack  use .get().getdefaultinstance if you cant get itemstack(item) to work.
     * @param breaksound custom break sound
     */
    public static void handleBreak(LivingEntity entity, ItemStack itemStack, SoundEvent breaksound) {
        LivingEntityPatch<?> patch = EpicFightCapabilities.getEntityPatch(entity, LivingEntityPatch.class);

        SoundEvent sound = breaksound != null ? breaksound : EpicFightSounds.NEUTRALIZE_MOBS.get();

        if (patch != null) {
            patch.getOriginal().setItemInHand(InteractionHand.MAIN_HAND, itemStack);
            Level level = entity.level();
            level.playSound(
                    null,
                    entity.getX(),
                    entity.getY(),
                    entity.getZ(),
                    sound,
                    SoundSource.PLAYERS,
                    1.0F,
                    0.75F
            );
            level.playSound(
                    null,
                    entity.getX(),
                    entity.getY(),
                    entity.getZ(),
                    EpicFightSounds.CLASH.get(),
                    SoundSource.PLAYERS,
                    1.0F,
                    4.55F
            );
            //todo:add broken sword fragments flying effect
        }
    }


    /**
     * replaces item with another item on breakage, for now handle the detection of item breakage on your own
     *
     * @param entity    if you don't know this uninstall rn!!$
     * @param itemStack use .get().getdefaultinstance if you cant get itemstack(item) to work.
     *
     */
    public static void handleBreak(LivingEntity entity, ItemStack itemStack) {
        LivingEntityPatch<?> patch = EpicFightCapabilities.getEntityPatch(entity, LivingEntityPatch.class);

        SoundEvent sound = EpicFightSounds.NEUTRALIZE_MOBS.get();

        if (patch != null) {
            patch.getOriginal().setItemInHand(InteractionHand.MAIN_HAND, itemStack);
            Level level = entity.level();
            level.playSound(
                    null,
                    entity.getX(),
                    entity.getY(),
                    entity.getZ(),
                    sound,
                    SoundSource.PLAYERS,
                    1.0F,
                    0.55F
            );
        }


    }


}

