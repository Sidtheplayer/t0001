package sid.base.gameasset.animations;

import sid.base.gameasset.ReusableEventsAndUtils;
import sid.base.utils.ReusableAnimEvents;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.api.animation.property.AnimationEvent;
import yesman.epicfight.api.animation.property.AnimationProperty;
import yesman.epicfight.api.animation.property.MoveCoordFunctions;
import yesman.epicfight.api.animation.types.EmoteAnimation;
import yesman.epicfight.api.animation.types.LongHitAnimation;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.utils.TimePairList;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.gameasset.Armatures;
import yesman.epicfight.model.armature.HumanoidArmature;
import yesman.epicfight.world.capabilities.entitypatch.MobPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.item.CapabilityItem;
import yesman.epicfight.world.capabilities.item.Style;
import yesman.epicfight.world.capabilities.item.WeaponCapability;

import static sid.base.gameasset.ReusableEventsAndUtils.getAnimTimeFromFrame;

public class MiscAnimations {

    public static AnimationManager.AnimationAccessor<EmoteAnimation> ALLOW_ME;

    public static AnimationManager.AnimationAccessor<EmoteAnimation> WHOISTHISGUY;

    public static AnimationManager.AnimationAccessor<LongHitAnimation> RAG_DOLL_UP_HIGH;
    public static AnimationManager.AnimationAccessor<LongHitAnimation> RAG_DOLL_STUN_UP;
    public static AnimationManager.AnimationAccessor<LongHitAnimation> RAG_DOLL_BACK;

    public static AnimationManager.AnimationAccessor<LongHitAnimation> SPECIAL_GUARD_BREAK;


    public static void build(AnimationManager.AnimationBuilder builder) {

        Armatures.ArmatureAccessor<HumanoidArmature> biped = Armatures.BIPED;

        SPECIAL_GUARD_BREAK = builder.nextAccessor("biped/combat/special_guard_break", ac ->
                new LongHitAnimation(0.15f, ac, biped)
                        .addEvents(AnimationProperty.StaticAnimationProperty.ON_BEGIN_EVENTS,
                                AnimationEvent.SimpleEvent.create(Animations.ReusableSources.SET_TOOLS_BACK, AnimationEvent.Side.CLIENT))
                        .addEvents(

                                AnimationEvent.InTimeEvent.create(getAnimTimeFromFrame(95), (e, s, p) -> {

                                    if (e instanceof PlayerPatch<?> pp) {
                                        if (pp.isLogicalClient()) return;
                                        CapabilityItem cap = pp.getAdvancedHoldingItemCapability(pp.getPrimaryHand());
                                        if (cap instanceof WeaponCapability wp) {
                                            Style currentStyle = wp.getStyle(pp);
                                            AssetAccessor<? extends StaticAnimation> d_idle = wp.getMovesetForStyle(currentStyle).getLivingMotionModifiers().getOrDefault(LivingMotions.IDLE, Animations.BIPED_IDLE);
                                            pp.playAnimationSynchronized(d_idle, 1.45f);
                                        }
                                    }

                                    if (e instanceof MobPatch<?> mobPatch) {
                                        AssetAccessor<? extends StaticAnimation> idle = mobPatch.getAnimator().getLivingAnimation(LivingMotions.IDLE, Animations.ZOMBIE_IDLE);
                                        mobPatch.playAnimation(idle, 2.65f);
                                    }


                                }, AnimationEvent.Side.BOTH)
                        )

                        .addEvents(AnimationProperty.StaticAnimationProperty.ON_END_EVENTS,
                                AnimationEvent.SimpleEvent.create(Animations.ReusableSources.REVERT_TO_HANDS, AnimationEvent.Side.CLIENT))


        );

        //Generated rag dolls from blender
        RAG_DOLL_BACK = builder.nextAccessor("biped/simulated/funny_ragdoll", ac ->
                new LongHitAnimation(0.2f, ac, biped)
                        .addProperty(AnimationProperty.ActionAnimationProperty.NO_GRAVITY_TIME, TimePairList.create(0.2f, 0.9f))
                        .addProperty(AnimationProperty.ActionAnimationProperty.MOVE_VERTICAL, true)
                        .addProperty(AnimationProperty.StaticAnimationProperty.PLAY_SPEED_MODIFIER, ReusableAnimEvents.ONE50PERCENT)
        );

        RAG_DOLL_UP_HIGH = builder.nextAccessor("biped/simulated/ragdoll_parabola_u", ac ->
                new LongHitAnimation(0.1f, ac, biped)
                        .addProperty(AnimationProperty.ActionAnimationProperty.NO_GRAVITY_TIME, TimePairList.create(0.0f, 2.90f))
                        .addProperty(AnimationProperty.ActionAnimationProperty.COORD_SET_TICK, MoveCoordFunctions.RAW_COORD)
                        .addProperty(AnimationProperty.ActionAnimationProperty.COORD_GET, MoveCoordFunctions.MODEL_COORD)
                        .addProperty(AnimationProperty.StaticAnimationProperty.PLAY_SPEED_MODIFIER, ReusableAnimEvents.DOUBLE)
        );

        RAG_DOLL_STUN_UP = builder.nextAccessor("biped/simulated/ragdoll_stun", ac ->
                new LongHitAnimation(0.1f, ac, biped)
                        .addProperty(AnimationProperty.ActionAnimationProperty.NO_GRAVITY_TIME, TimePairList.create(0.0f, 1.50f))
                        .addProperty(AnimationProperty.ActionAnimationProperty.MOVE_VERTICAL, true)
                        .addProperty(AnimationProperty.StaticAnimationProperty.PLAY_SPEED_MODIFIER, ReusableAnimEvents.ONE25PERCENT)
                        .addProperty(AnimationProperty.ActionAnimationProperty.IS_DEATH_ANIMATION, true)
        );


        ALLOW_ME = builder.nextAccessor("biped/emote/allowme", emoteAnimationAnimationAccessor ->
                new EmoteAnimation(0.0F, false, emoteAnimationAnimationAccessor, biped)
                        .addEvents(AnimationProperty.StaticAnimationProperty.ON_BEGIN_EVENTS, AnimationEvent.SimpleEvent.create(Animations.ReusableSources.SET_TOOLS_BACK, AnimationEvent.Side.CLIENT))
                        .addEvents(AnimationProperty.StaticAnimationProperty.ON_END_EVENTS, AnimationEvent.SimpleEvent.create(Animations.ReusableSources.REVERT_TO_HANDS, AnimationEvent.Side.CLIENT))
                        .addEvents(AnimationProperty.StaticAnimationProperty.ON_BEGIN_EVENTS, AnimationEvent.SimpleEvent.create(((entitypatch, animation, params) -> {
                                    ReusableEventsAndUtils.sendBypassedChatMessage(entitypatch, "You call that Kung fu? Allow me");
                                }), AnimationEvent.Side.LOCAL_CLIENT)
                        ));


        WHOISTHISGUY = builder.nextAccessor("biped/emote/who_is_this_guy", accessor ->
                new EmoteAnimation(-0.69F, false, accessor, biped)
                        .addEvents(AnimationProperty.StaticAnimationProperty.ON_BEGIN_EVENTS, AnimationEvent.SimpleEvent.create(Animations.ReusableSources.SET_TOOLS_BACK, AnimationEvent.Side.CLIENT))
                        .addEvents(AnimationProperty.StaticAnimationProperty.ON_END_EVENTS, AnimationEvent.SimpleEvent.create(Animations.ReusableSources.REVERT_TO_HANDS, AnimationEvent.Side.CLIENT))

        );


    }
}
