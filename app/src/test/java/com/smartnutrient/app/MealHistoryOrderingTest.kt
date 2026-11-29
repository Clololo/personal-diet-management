package com.smartnutrient.app

import org.junit.Assert.assertEquals
import org.junit.Test

class MealHistoryOrderingTest {
    private val rice = EntryFoodCatalog.items.first { it.name == "米饭" }
    private val egg = EntryFoodCatalog.items.first { it.name == "鸡蛋" }
    private val tomatoEgg = EntryFoodCatalog.items.first { it.name == "番茄炒蛋" }
    private val chicken = EntryFoodCatalog.items.first { it.name == "鸡胸肉" }

    @Test
    fun breakfastChoicesLeadTheEmptyQueryListByDescendingFrequency() {
        val history = listOf(
            log(1, rice, Meal.BREAKFAST),
            log(2, egg, Meal.BREAKFAST),
            log(3, egg, Meal.BREAKFAST),
            log(4, egg, Meal.BREAKFAST),
            log(5, rice, Meal.BREAKFAST),
            log(6, tomatoEgg, Meal.LUNCH),
        )
        val frequency = MealHistoryRules.frequency(history, Meal.BREAKFAST)

        val results = FoodSearch.search(
            foods = listOf(rice, egg, tomatoEgg, chicken),
            query = "",
            favorites = setOf(tomatoEgg.id),
            recent = listOf(rice.id),
            mealFrequency = frequency,
        )

        assertEquals(listOf("鸡蛋", "米饭", "番茄炒蛋", "鸡胸肉"), results.map { it.name })
    }

    @Test
    fun eachMealUsesOnlyItsOwnHistory() {
        val history = listOf(
            log(1, egg, Meal.BREAKFAST),
            log(2, egg, Meal.BREAKFAST),
            log(3, rice, Meal.LUNCH),
            log(4, rice, Meal.LUNCH),
            log(5, rice, Meal.LUNCH),
            log(6, tomatoEgg, Meal.DINNER),
            log(7, tomatoEgg, Meal.DINNER),
            log(8, chicken, Meal.SNACK),
        )

        assertEquals(mapOf(egg.id to 2), MealHistoryRules.frequency(history, Meal.BREAKFAST))
        assertEquals(mapOf(rice.id to 3), MealHistoryRules.frequency(history, Meal.LUNCH))
        assertEquals(mapOf(tomatoEgg.id to 2), MealHistoryRules.frequency(history, Meal.DINNER))
        assertEquals(mapOf(chicken.id to 1), MealHistoryRules.frequency(history, Meal.SNACK))
    }

    @Test
    fun equalFrequencyKeepsFavoriteThenRecentOrderingStable() {
        val history = listOf(
            log(1, chicken, Meal.LUNCH),
            log(2, egg, Meal.LUNCH),
        )

        val results = FoodSearch.search(
            foods = listOf(rice, egg, tomatoEgg, chicken),
            query = "",
            favorites = setOf(chicken.id),
            recent = listOf(egg.id),
            mealFrequency = MealHistoryRules.frequency(history, Meal.LUNCH),
        )

        assertEquals(listOf("鸡胸肉", "鸡蛋", "米饭", "番茄炒蛋"), results.map { it.name })
    }

    private fun log(id: Long, food: FoodItem, meal: Meal) =
        FoodLog(id, food, 100.0, meal, OilLevel.ZERO, SaltLevel.ZERO)
}
