package com.rinkynooble.eyesperformancefix.mixin;

import com.rinkynooble.eyesperformancefix.CachedIds;
import com.rinkynooble.eyesperformancefix.EffectRefresh;
import com.rinkynooble.eyesperformancefix.EyesPerformanceFix;
import net.mcreator.theeyesareback.procedures.EyeColonyStage3OnEntityTickUpdateProcedure;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * The third-stage satellite's tick. Every tick it searches every entity within 75 blocks, sorted by
 * distance, to roll meteors for each player, then every entity within 125 blocks, sorted by distance,
 * to give every eYe mob Speed III, Jump Boost II and Resistance I for 5 ticks.
 *
 * <ul>
 *   <li>The meteor loop only acts on players, so its search looks up players only (a class-indexed
 *       lookup, which keeps the original list's relative order). The original still sorts them, so the
 *       loop sees the same players in the same order.</li>
 *   <li>The 125-block list isn't sorted: each effect goes to one mob, so the order changes nothing.</li>
 *   <li>An effect is re-applied only when the mob doesn't have it at that amplifier, or has 2 ticks or
 *       fewer of it left. Whichever of the mob and the satellite ticks first, the effect never runs
 *       out while the mob is in range. A mob that leaves keeps it 2 to 5 more ticks (4 to 5 before).</li>
 * </ul>
 */
@Mixin(value = EyeColonyStage3OnEntityTickUpdateProcedure.class, remap = false)
public abstract class EyeColonyStage3TickMixin {
    private static final String GET_ENTITIES =
            "Lnet/minecraft/world/level/LevelAccessor;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;";
    private static final String SORTED = "Ljava/util/stream/Stream;sorted(Ljava/util/Comparator;)Ljava/util/stream/Stream;";

    @Redirect(method = "execute", at = @At(value = "INVOKE", target = GET_ENTITIES, ordinal = 0, remap = true))
    private static List<Entity> eyesperformancefix$playersOnly(LevelAccessor world, Class<Entity> type, AABB box,
                                                               Predicate<? super Entity> filter) {
        if (!EyesPerformanceFix.enabled) {
            return world.getEntitiesOfClass(type, box, filter);
        }
        // The meteor loop does nothing for an entity that isn't a player.
        return new ArrayList<>(world.getEntitiesOfClass(Player.class, box, filter));
    }

    @Redirect(method = "execute", at = @At(value = "INVOKE", target = SORTED, ordinal = 1))
    private static Stream<Entity> eyesperformancefix$unsortedMobs(Stream<Entity> stream, Comparator<? super Entity> order) {
        return EyesPerformanceFix.enabled ? stream : stream.sorted(order);
    }

    @Redirect(method = "execute", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/LivingEntity;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;)Z"))
    private static boolean eyesperformancefix$addEffect(LivingEntity entity, MobEffectInstance effect) {
        if (EyesPerformanceFix.enabled && effect.getDuration() == 5) {
            // Speed III, Jump Boost II, Resistance I for 5 ticks: refresh at 2 ticks left.
            return EffectRefresh.addUnlessFresh(entity, effect, 3);
        }
        return entity.addEffect(effect);
    }

    // The `eye:mob` tag key (and two more), built from a string for every entity in range.

    @Redirect(method = "execute", at = @At(value = "NEW", target = "(Ljava/lang/String;)Lnet/minecraft/resources/ResourceLocation;"))
    @SuppressWarnings("removal") // The constructor the original calls.
    private static ResourceLocation eyesperformancefix$location(String id) {
        return EyesPerformanceFix.enabled ? CachedIds.location(id) : new ResourceLocation(id);
    }

    @Redirect(method = "execute", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/tags/TagKey;create(Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/tags/TagKey;"))
    private static <T> TagKey<T> eyesperformancefix$tag(ResourceKey<? extends Registry<T>> registry, ResourceLocation id) {
        return EyesPerformanceFix.enabled ? CachedIds.tag(registry, id) : TagKey.create(registry, id);
    }
}
