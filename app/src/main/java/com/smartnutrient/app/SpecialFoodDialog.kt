package com.smartnutrient.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
internal fun SpecialFoodDialog(
    model: AppState,
    onDismiss: () -> Unit,
    onSave: (SpecialFoodInput) -> Unit,
) {
    val editing = model.editingSpecial
    val initial = editing?.food?.nutrients
    var grams by rememberSaveable { mutableStateOf(editing?.grams?.let(::formatInput) ?: "") }
    var calories by rememberSaveable { mutableStateOf(initial?.caloriesKcal?.let(::formatInput) ?: "") }
    var protein by rememberSaveable { mutableStateOf(initial?.proteinG?.let(::formatInput) ?: "") }
    var fat by rememberSaveable { mutableStateOf(initial?.fatG?.let(::formatInput) ?: "") }
    var saturatedFat by rememberSaveable { mutableStateOf(initial?.saturatedFatG?.let(::formatInput) ?: "") }
    var carbohydrate by rememberSaveable { mutableStateOf(initial?.carbohydrateG?.let(::formatInput) ?: "") }
    var fiber by rememberSaveable { mutableStateOf(initial?.fiberG?.let(::formatInput) ?: "") }
    var sugar by rememberSaveable { mutableStateOf(initial?.sugarG?.let(::formatInput) ?: "") }
    var addedSugar by rememberSaveable { mutableStateOf(initial?.addedSugarG?.let(::formatInput) ?: "") }
    var sodium by rememberSaveable { mutableStateOf(initial?.sodiumMg?.let(::formatInput) ?: "") }
    var potassium by rememberSaveable { mutableStateOf(initial?.potassiumMg?.let(::formatInput) ?: "") }
    var cholesterol by rememberSaveable { mutableStateOf(initial?.cholesterolMg?.let(::formatInput) ?: "") }

    val input = SpecialFoodInput(
        grams = grams.toDoubleOrNull() ?: 0.0,
        caloriesKcal = calories.toDoubleOrNull() ?: 0.0,
        proteinG = protein.toDoubleOrNull() ?: 0.0,
        fatG = fat.toDoubleOrNull() ?: 0.0,
        saturatedFatG = saturatedFat.toDoubleOrNull() ?: 0.0,
        carbohydrateG = carbohydrate.toDoubleOrNull() ?: 0.0,
        fiberG = fiber.toDoubleOrNull() ?: 0.0,
        sugarG = sugar.toDoubleOrNull() ?: 0.0,
        addedSugarG = addedSugar.toDoubleOrNull(),
        sodiumMg = sodium.toDoubleOrNull() ?: 0.0,
        potassiumMg = potassium.toDoubleOrNull() ?: 0.0,
        cholesterolMg = cholesterol.toDoubleOrNull() ?: 0.0,
    )
    val canSubmit = SpecialFoodRules.canSubmit(input)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = Night,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth().fillMaxHeight(.94f),
        ) {
            Column(Modifier.padding(18.dp).imePadding()) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(if (editing == null) SpecialFoodRules.NAME else "编辑特殊食物", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Text("仅支持加餐，按本次实际摄入填写", color = Alert, fontSize = 12.sp)
                    }
                    TextButton(onClick = onDismiss) { Text("关闭", color = Muted) }
                }
                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("本份重量", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    SpecialInput("重量 g", grams) { grams = numeric(it) }
                    Text("营养含量（本份全部）", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text("请填写这一份特殊食物本身的全部营养；未填写的项目按 0 计入。", color = Muted, fontSize = 11.sp)
                    SpecialInput("能量 kcal", calories) { calories = numeric(it) }
                    SpecialInput("蛋白质 g", protein) { protein = numeric(it) }
                    SpecialInput("脂肪 g", fat) { fat = numeric(it) }
                    SpecialInput("饱和脂肪 g", saturatedFat) { saturatedFat = numeric(it) }
                    SpecialInput("碳水化合物 g", carbohydrate) { carbohydrate = numeric(it) }
                    SpecialInput("膳食纤维 g", fiber) { fiber = numeric(it) }
                    SpecialInput("总糖 g", sugar) { sugar = numeric(it) }
                    SpecialInput("添加糖 g（可留空）", addedSugar) { addedSugar = numeric(it) }
                    SpecialInput("钠 mg", sodium) { sodium = numeric(it) }
                    SpecialInput("钾 mg", potassium) { potassium = numeric(it) }
                    SpecialInput("胆固醇 mg", cholesterol) { cholesterol = numeric(it) }
                }
                if (!canSubmit) {
                    Text(
                        if (input.grams <= 0.0) "请输入大于 0 克的重量" else "营养值不能为负数，添加糖不能高于总糖",
                        color = Alert,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                Button(
                    onClick = { onSave(input) },
                    enabled = canSubmit,
                    modifier = Modifier.fillMaxWidth().height(54.dp).padding(top = 10.dp),
                    shape = RoundedCornerShape(15.dp),
                ) {
                    Text(if (editing == null) "加入加餐" else "保存修改", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SpecialInput(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, color = Muted) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(13.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Mint,
            unfocusedBorderColor = Hairline,
            focusedTextColor = Ink,
            unfocusedTextColor = Ink,
            cursorColor = Mint,
        ),
    )
}

private fun numeric(value: String): String = value.filter { it.isDigit() || it == '.' }

private fun formatInput(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else "%.1f".format(value)
