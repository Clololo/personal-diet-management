package com.smartnutrient.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpecialFoodRulesTest {
    @Test
    fun specialFoodIsAvailableOnlyForSnacks() {
        assertTrue(SpecialFoodRules.canLogTo(Meal.SNACK))
        assertFalse(SpecialFoodRules.canLogTo(Meal.BREAKFAST))
        assertFalse(SpecialFoodRules.canLogTo(Meal.LUNCH))
        assertFalse(SpecialFoodRules.canLogTo(Meal.DINNER))

        val special = SpecialFoodRules.toFood(
            SpecialFoodInput(grams = 100.0, caloriesKcal = 200.0),
            existingIds = emptySet(),
        )
        assertTrue(SpecialFoodRules.isSelectable(special, Meal.SNACK))
        assertFalse(SpecialFoodRules.isSelectable(special, Meal.BREAKFAST))
        assertFalse(SpecialFoodRules.isSelectable(special, Meal.LUNCH))
        assertFalse(SpecialFoodRules.isSelectable(special, Meal.DINNER))

        val ordinary = EntryFoodCatalog.items.first { it.name == "苹果" }
        assertTrue(SpecialFoodRules.isSelectable(ordinary, Meal.SNACK))
        assertTrue(SpecialFoodRules.isSelectable(ordinary, Meal.BREAKFAST))
    }
    @Test
    fun enteredValuesBecomeOneSpecialFoodWithTheEnteredWeight() {
        val input = SpecialFoodInput(
            grams = 175.0,
            caloriesKcal = 420.0,
            proteinG = 22.5,
            fatG = 14.0,
            saturatedFatG = 4.5,
            carbohydrateG = 48.0,
            fiberG = 7.0,
            sugarG = 8.0,
            addedSugarG = 2.0,
            sodiumMg = 610.0,
            potassiumMg = 450.0,
            cholesterolMg = 35.0,
        )

        val food = SpecialFoodRules.toFood(input, existingIds = emptySet())
        val logged = NutritionEngine.recordSnapshot(food, input.grams, OilLevel.ZERO, SaltLevel.ZERO)

        assertEquals("特殊食物", food.name)
        assertEquals("每份", food.basis)
        assertEquals("特殊食物", food.category)
        assertEquals(FoodKind.SPECIAL, FoodKind.of(food))
        assertEquals(FoodDataQuality.USER_ENTERED, food.dataQuality)
        assertEquals(420.0, food.nutrients.caloriesKcal, 0.01)
        assertEquals(22.5, food.nutrients.proteinG, 0.01)
        assertEquals(14.0, food.nutrients.fatG, 0.01)
        assertEquals(4.5, food.nutrients.saturatedFatG, 0.01)
        assertEquals(48.0, food.nutrients.carbohydrateG, 0.01)
        assertEquals(7.0, food.nutrients.fiberG, 0.01)
        assertEquals(8.0, food.nutrients.sugarG, 0.01)
        assertEquals(2.0, food.nutrients.addedSugarG!!, 0.01)
        assertEquals(610.0, food.nutrients.sodiumMg, 0.01)
        assertEquals(450.0, food.nutrients.potassiumMg, 0.01)
        assertEquals(35.0, food.nutrients.cholesterolMg, 0.01)
        assertEquals(420.0, logged.caloriesKcal, 0.01)
        assertEquals(610.0, logged.sodiumMg, 0.01)
    }

    @Test
    fun blankOrNonPositiveWeightIsRejected() {
        assertFalse(SpecialFoodRules.canSubmit(SpecialFoodInput()))
        assertFalse(SpecialFoodRules.canSubmit(SpecialFoodInput(grams = 0.0)))
        assertTrue(SpecialFoodRules.canSubmit(SpecialFoodInput(grams = 1.0)))
    }

    @Test
    fun negativeOrImpossibleAmountsAreRejected() {
        assertFalse(SpecialFoodRules.canSubmit(SpecialFoodInput(grams = 100.0, sodiumMg = -1.0)))
        assertFalse(SpecialFoodRules.canSubmit(SpecialFoodInput(grams = 100.0, sugarG = 5.0, addedSugarG = 6.0)))
    }
    @Test
    fun specialFoodRoundTripsThroughBackupWithUserEnteredQuality() {
        val input = SpecialFoodInput(grams = 125.0, caloriesKcal = 333.0, proteinG = 12.0, sodiumMg = 456.0)
        val food = SpecialFoodRules.toFood(input, existingIds = emptySet())
        val date = java.time.LocalDate.of(2026, 11, 29)
        val state = PersistedState(
            days = mapOf(date to DayLog(date, listOf(FoodLog(7, food, 125.0, Meal.SNACK, OilLevel.ZERO, SaltLevel.ZERO)))),
            customFoods = listOf(food),
        )

        val restored = DataCodec.decode(DataCodec.exportState(state))
        val restoredFood = restored.logsByDate.getValue(date).single().food
        assertEquals(FoodKind.SPECIAL, FoodKind.of(restoredFood))
        assertEquals(FoodDataQuality.USER_ENTERED, restoredFood.dataQuality)
        assertEquals(333.0, restoredFood.nutrients.caloriesKcal, 0.01)
        assertEquals(456.0, restoredFood.nutrients.sodiumMg, 0.01)
    }


    @Test
    fun specialFoodCannotBeCopiedIntoAnotherMeal() {
        val special = SpecialFoodRules.toFood(
            SpecialFoodInput(grams = 100.0, caloriesKcal = 200.0),
            existingIds = emptySet(),
        )
        val source = listOf(FoodLog(1L, special, 100.0, Meal.SNACK, OilLevel.ZERO, SaltLevel.ZERO))

        assertTrue(MealRules.copyMeal(source, Meal.SNACK, Meal.LUNCH, 2L).isEmpty())
        assertEquals(1, MealRules.copyDay(source, 2L).size)
    }
}
