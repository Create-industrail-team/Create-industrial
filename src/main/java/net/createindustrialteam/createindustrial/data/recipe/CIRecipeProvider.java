package net.createindustrialteam.createindustrial.data.recipe;

import com.simibubi.create.api.data.recipe.ProcessingRecipeGen;
import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public class CIRecipeProvider extends RecipeProvider {
    static final List<ProcessingRecipeGen<?, ?, ?>> GENERATORS = new ArrayList<>();
    protected final List<GeneratedRecipe> all = new ArrayList<>();

    public CIRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(@NotNull RecipeOutput recipeOutput) {
        all.forEach(c -> c.register(recipeOutput));
        CreateIndustrial.LOGGER.info("{} registered {} recipe{}", getName(), all.size(), all.size() == 1 ? "" : "s");
    }

    protected GeneratedRecipe register(GeneratedRecipe recipe) {
        all.add(recipe);
        return recipe;
    }

    @FunctionalInterface
    public interface GeneratedRecipe {
        void register(RecipeOutput consumer);
    }

    protected static class GeneratedRecipeBuilderBase<T extends GeneratedRecipeBuilderBase<T>> {
        protected ItemLike result;
        protected int amount;
        protected RecipeCategory category;
        protected Criterion<InventoryChangeTrigger.TriggerInstance> trigger;

        public GeneratedRecipeBuilderBase(ItemLike result) {
            this.result = result;
            this.amount = 1;
            this.category = RecipeCategory.MISC;
        }

        @SuppressWarnings("unchecked")
        public T returns(int amount) {
            this.amount = amount;
            return (T) this;
        }

        @SuppressWarnings("unchecked")
        public T withCategory(RecipeCategory category) {
            this.category = category;
            return (T) this;
        }

        @SuppressWarnings("unchecked")
        public T unlockedBy(ItemLike item) {
            this.trigger = has(item);
            return (T) this;
        }

        @SuppressWarnings("unchecked")
        public T unlockedBy(Supplier<? extends ItemLike> item) {
            this.trigger = has(item.get());
            return (T) this;
        }

        @SuppressWarnings("unchecked")
        public T unlockedByTag(TagKey<Item> tag) {
            this.trigger = has(tag);
            return (T) this;
        }

        protected ResourceLocation createLocation(String recipeType) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(result.asItem());
            return ResourceLocation.fromNamespaceAndPath(CreateIndustrial.MODID, recipeType + "/" + id.getPath());
        }
    }

    public static void registerAllProcessing(DataGenerator gen, PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        GENERATORS.add(new CIEngravingRecipeGen(output, registries));
        GENERATORS.add(new CIPressureCuttingRecipeGen(output, registries));

        gen.addProvider(true, new DataProvider() {
            @Override
            public String getName() {
                return "Create Industrial's Processing Recipes";
            }

            @Override
            public CompletableFuture<?> run(CachedOutput dc) {
                return CompletableFuture.allOf(GENERATORS.stream()
                        .map(gen -> gen.run(dc))
                        .toArray(CompletableFuture[]::new));
            }
        });
    }
}
