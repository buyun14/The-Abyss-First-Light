package net.yezon.theabyss.station;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.yezon.theabyss.init.TheabyssModRecipeTypes;
import net.yezon.theabyss.jei_recipes.AbstractWorkstationRecipe;
import net.yezon.theabyss.jei_recipes.ArcaneRecipeTypeRecipe;
import net.yezon.theabyss.jei_recipes.CrystalCutterRecipeTypeRecipe;
import net.yezon.theabyss.jei_recipes.InfuserRecipeTypeRecipe;
import net.yezon.theabyss.jei_recipes.MortarRecipeTypeRecipe;
import net.yezon.theabyss.mixin.accessor.RecipeManagerAccessor;
import org.jspecify.annotations.Nullable;

public final class StationRecipes {
    private StationRecipes() {
    }

    private static <T extends AbstractWorkstationRecipe> Iterable<RecipeHolder<T>> all(@Nullable Level level, RecipeType<T> type) {
        if (level instanceof ServerLevel serverLevel) {
            return ((RecipeManagerAccessor)serverLevel.recipeAccess()).theabyss$recipes().byType(type);
        }
        return AbstractWorkstationRecipe.clientRecipes().byType(type);
    }

    public static ArcaneRecipeTypeRecipe arcane(ServerLevel level, ItemStack[] grid) {
        for (RecipeHolder<ArcaneRecipeTypeRecipe> holder : all(level, TheabyssModRecipeTypes.ARCANE_RECIPE_TYPE.get())) {
            List<Ingredient> ing = holder.value().getIngredients();
            if (!ing.get(0).test(grid[0])) {
                continue;
            }
            for (int turn = 0; turn < 8; turn++) {
                boolean ok = true;
                for (int i = 0; i < 8 && ok; i++) {
                    ok = ing.get(1 + (i + turn) % 8).test(grid[1 + i]);
                }
                if (ok) {
                    return holder.value();
                }
            }
        }
        return null;
    }

    public static MortarRecipeTypeRecipe mortar(ServerLevel level, ItemStack[] outer, ItemStack middle) {
        for (RecipeHolder<MortarRecipeTypeRecipe> holder : all(level, TheabyssModRecipeTypes.MORTAR_RECIPE_TYPE.get())) {
            List<Ingredient> ing = holder.value().getIngredients();
            if (ing.get(4).test(middle) && shapeless(ing.subList(0, 4), outer)) {
                return holder.value();
            }
        }
        return null;
    }

    public static InfuserRecipeTypeRecipe infuser(ServerLevel level, ItemStack[] inputs, ItemStack somnium) {
        return infuser(level, inputs, somnium, ItemStack.EMPTY);
    }

    public static InfuserRecipeTypeRecipe infuser(ServerLevel level, ItemStack[] inputs, ItemStack somnium, ItemStack energy) {
        return pickWithEnergy(
            all(level, TheabyssModRecipeTypes.INFUSER_RECIPE_TYPE.get()),
            recipe -> recipe.somniumIngredient().test(somnium) && shapeless(recipe.outerIngredients(), inputs),
            InfuserRecipeTypeRecipe::energyIngredient,
            energy
        );
    }

    public static CrystalCutterRecipeTypeRecipe cutter(ServerLevel level, ItemStack ore) {
        return cutter(level, ore, ItemStack.EMPTY);
    }

    public static CrystalCutterRecipeTypeRecipe cutter(ServerLevel level, ItemStack ore, ItemStack energy) {
        if (ore.isEmpty()) {
            return null;
        }
        return pickWithEnergy(
            all(level, TheabyssModRecipeTypes.CRYSTAL_CUTTER_RECIPE_TYPE.get()),
            recipe -> recipe.inputIngredient().test(ore),
            CrystalCutterRecipeTypeRecipe::energyIngredient,
            energy
        );
    }

    public static <T extends AbstractWorkstationRecipe> @Nullable T pickWithEnergy(
        Iterable<RecipeHolder<T>> holders,
        Predicate<T> inputMatches,
        Function<T, Ingredient> energyOf,
        ItemStack energy
    ) {
        RecipeHolder<T> picked = pickRecipe(
            holders,
            holder -> inputMatches.test(holder.value()),
            holder -> energyOf.apply(holder.value()).test(energy),
            !energy.isEmpty()
        );
        return picked != null ? picked.value() : null;
    }

    static <T> @Nullable T pickRecipe(
        Iterable<T> candidates,
        Predicate<T> inputMatches,
        Predicate<T> energyMatches,
        boolean hasEnergy
    ) {
        T fallback = null;
        for (T candidate : candidates) {
            if (!inputMatches.test(candidate)) {
                continue;
            }
            if (hasEnergy && energyMatches.test(candidate)) {
                return candidate;
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        return fallback;
    }

    public static boolean isCutterInput(@Nullable Level level, ItemStack stack) {
        return matchesAny(all(level, TheabyssModRecipeTypes.CRYSTAL_CUTTER_RECIPE_TYPE.get()), CrystalCutterRecipeTypeRecipe::inputIngredient, stack);
    }

    public static boolean isCutterEnergy(@Nullable Level level, ItemStack stack) {
        return matchesAny(all(level, TheabyssModRecipeTypes.CRYSTAL_CUTTER_RECIPE_TYPE.get()), CrystalCutterRecipeTypeRecipe::energyIngredient, stack);
    }

    public static boolean isInfuserSomnium(@Nullable Level level, ItemStack stack) {
        return matchesAny(all(level, TheabyssModRecipeTypes.INFUSER_RECIPE_TYPE.get()), InfuserRecipeTypeRecipe::somniumIngredient, stack);
    }

    public static boolean isInfuserEnergy(@Nullable Level level, ItemStack stack) {
        return matchesAny(all(level, TheabyssModRecipeTypes.INFUSER_RECIPE_TYPE.get()), InfuserRecipeTypeRecipe::energyIngredient, stack);
    }

    private static <T extends AbstractWorkstationRecipe> boolean matchesAny(
        Iterable<RecipeHolder<T>> holders, Function<T, Ingredient> ingredientOf, ItemStack stack
    ) {
        if (stack.isEmpty()) {
            return false;
        }
        for (RecipeHolder<T> holder : holders) {
            if (ingredientOf.apply(holder.value()).test(stack)) {
                return true;
            }
        }
        return false;
    }

    private static boolean shapeless(List<Ingredient> ingredients, ItemStack[] stacks) {
        if (ingredients.size() != stacks.length) {
            return false;
        }
        return assign(ingredients, stacks, 0, new boolean[stacks.length]);
    }

    private static boolean assign(List<Ingredient> ingredients, ItemStack[] stacks, int i, boolean[] used) {
        if (i == ingredients.size()) {
            return true;
        }
        for (int s = 0; s < stacks.length; s++) {
            if (!used[s] && ingredients.get(i).test(stacks[s])) {
                used[s] = true;
                if (assign(ingredients, stacks, i + 1, used)) {
                    return true;
                }
                used[s] = false;
            }
        }
        return false;
    }
}
