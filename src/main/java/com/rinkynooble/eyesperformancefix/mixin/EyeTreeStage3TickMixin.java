package com.rinkynooble.eyesperformancefix.mixin;

import com.rinkynooble.eyesperformancefix.CachedIds;
import com.rinkynooble.eyesperformancefix.EyesPerformanceFix;
import net.mcreator.theeyesareback.procedures.EyeTreeStage3OnEntityTickUpdateProcedure;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The third-stage tree's tick checks the `eye:mob` tag of every entity within 20 blocks on every tick
 * (and within 50 blocks now and then), building the tag key from a string each time. Its tag keys are
 * built once instead.
 */
@Mixin(value = EyeTreeStage3OnEntityTickUpdateProcedure.class, remap = false)
public abstract class EyeTreeStage3TickMixin {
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
