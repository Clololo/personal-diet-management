package com.smartnutrient.app

data class SpecialFoodInput(
    val grams: Double = 0.0,
    val caloriesKcal: Double = 0.0,
    val proteinG: Double = 0.0,
    val fatG: Double = 0.0,
    val saturatedFatG: Double = 0.0,
    val carbohydrateG: Double = 0.0,
    val fiberG: Double = 0.0,
    val sugarG: Double = 0.0,
    val addedSugarG: Double? = null,
    val sodiumMg: Double = 0.0,
    val potassiumMg: Double = 0.0,
    val cholesterolMg: Double = 0.0,
)

object SpecialFoodRules {
    const val NAME = "特殊食物"
    const val CATEGORY = "特殊食物"

    fun canLogTo(meal: Meal): Boolean = meal == Meal.SNACK

    fun isSelectable(food: FoodItem, meal: Meal): Boolean =
        meal == Meal.SNACK || FoodKind.of(food) != FoodKind.SPECIAL

    fun canSubmit(input: SpecialFoodInput): Boolean {
        val nutrients = listOf(
            input.caloriesKcal,
            input.proteinG,
            input.fatG,
            input.saturatedFatG,
            input.carbohydrateG,
            input.fiberG,
            input.sugarG,
            input.sodiumMg,
            input.potassiumMg,
            input.cholesterolMg,
        )
        return input.grams > 0.0 &&
            nutrients.all { it >= 0.0 && it.isFinite() } &&
            input.addedSugarG?.let { it >= 0.0 && it <= input.sugarG + 0.01 } != false
    }

    fun toFood(input: SpecialFoodInput, existingIds: Set<Int>): FoodItem {
        require(canSubmit(input)) { "特殊食物需要有效重量与非负营养值" }
        val nutrients = FoodNutrients(
            caloriesKcal = input.caloriesKcal,
            proteinG = input.proteinG,
            fatG = input.fatG,
            saturatedFatG = input.saturatedFatG,
            carbohydrateG = input.carbohydrateG,
            fiberG = input.fiberG,
            sugarG = input.sugarG,
            sodiumMg = input.sodiumMg,
            potassiumMg = input.potassiumMg,
            cholesterolMg = input.cholesterolMg,
            addedSugarG = input.addedSugarG,
        )
        return FoodItem(
            id = FoodIdRules.nextCustomId(NAME, input.caloriesKcal, existingIds),
            name = NAME,
            pinyin = "teshushiwu",
            initials = "tssw",
            category = CATEGORY,
            basis = "每份",
            nutrients = nutrients,
            aliases = listOf("每份${formatGrams(input.grams)}g"),
            method = "加餐自由填写",
            source = "用户输入",
            confidence = "用户填写",
            dataQuality = FoodDataQuality.USER_ENTERED,
        )
    }

    private fun formatGrams(grams: Double): String =
        if (grams % 1.0 == 0.0) grams.toInt().toString() else "%.1f".format(grams)
}