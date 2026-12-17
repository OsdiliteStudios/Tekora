package net.osdilites.tekora.recipes;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.osdilites.tekora.Tekora;

import java.util.Optional;

public class TekoraRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, Tekora.MODID);

    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, Tekora.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<DepotRecipe>> DEPOT_SERIALIZER =
            SERIALIZERS.register("depot", () -> new RecipeSerializer<>(DepotRecipe.CODEC, DepotRecipe.STREAM_CODEC));
    public static final DeferredHolder<RecipeType<?>, RecipeType<DepotRecipe>> DEPOT_TYPE =
            TYPES.register("depot", () -> new RecipeType<DepotRecipe>() {
                @Override
                public String toString() {
                    return "depot";
                }
            });

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ApplyingRecipe>> APPLYING_SERIALIZER =
            SERIALIZERS.register("applying", () -> new RecipeSerializer<>(ApplyingRecipe.CODEC, ApplyingRecipe.STREAM_CODEC));
    public static final DeferredHolder<RecipeType<?>, RecipeType<ApplyingRecipe>> APPLYING_TYPE =
            TYPES.register("applying", () -> new RecipeType<ApplyingRecipe>() {
                @Override
                public String toString() {
                    return "applying";
                }
            });

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<PrintingRecipe>> PRINTING_SERIALIZER =
            SERIALIZERS.register("printing", () -> new RecipeSerializer<>(PrintingRecipe.CODEC, PrintingRecipe.STREAM_CODEC));
    public static final DeferredHolder<RecipeType<?>, RecipeType<PrintingRecipe>> PRINTING_TYPE =
            TYPES.register("printing", () -> new RecipeType<PrintingRecipe>() {
                @Override
                public String toString() {
                    return "printing";
                }
            });

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BasinRecipe>> BASIN_SERIALIZER =
            SERIALIZERS.register("basin", () -> new RecipeSerializer<>(BasinRecipe.CODEC, BasinRecipe.STREAM_CODEC));
    public static final DeferredHolder<RecipeType<?>, RecipeType<BasinRecipe>> BASIN_TYPE =
            TYPES.register("basin", () -> new RecipeType<BasinRecipe>() {
                @Override
                public String toString() {
                    return "basin";
                }
            });

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ReactionRecipe>> REACTION_SERIALIZER =
            SERIALIZERS.register("reaction", () -> new RecipeSerializer<>(ReactionRecipe.CODEC, ReactionRecipe.STREAM_CODEC));
    public static final DeferredHolder<RecipeType<?>, RecipeType<ReactionRecipe>> REACTION_TYPE =
            TYPES.register("reaction", () -> new RecipeType<ReactionRecipe>() {
                @Override
                public String toString() {
                    return "reaction";
                }
            });

    public static <S extends RecipeInput, T extends Recipe<S>> Optional<RecipeHolder<T>> getCurrentRecipe(ServerLevel level, RecipeType<T> recipeType, S input) {
        return level.recipeAccess()
                .getRecipeFor(recipeType, input, level);
    }

    /**
     * For if getCurrentRecipe() cannot find a recipe, but a manual linear search implementation can.
     * Note: this can get very slow if there are many recipes belonging to recipeType,
     * so this is not recommended for most use cases.
     */
    public static <S extends RecipeInput, T extends Recipe<S>> Optional<RecipeHolder<T>> getFirstRecipe(ServerLevel level, RecipeType<T> recipeType, S input) {
        Optional<RecipeHolder<T>> val = Optional.ofNullable(null);
        var recipeMapType = level.recipeAccess().recipeMap().byType(recipeType);

        for (var it = recipeMapType.iterator(); it.hasNext(); ) {
            RecipeHolder<T> holder = it.next();
            if (holder.value().matches(input, level)) {
                val = Optional.of(holder);
                break;
            }
        }

        return val;
    }

    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
        TYPES.register(eventBus);
    }
}
