package com.example.pr8_stepanov

import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var etCountryName: EditText
    private lateinit var btnSearch: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvStatus: TextView
    private lateinit var tvResult: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Инициализация элементов верстки
        etCountryName = findViewById(R.id.etCountryName)
        btnSearch = findViewById(R.id.btnSearch)
        progressBar = findViewById(R.id.progressBar)
        tvStatus = findViewById(R.id.tvStatus)
        tvResult = findViewById(R.id.tvResult)

        btnSearch.setOnClickListener {
            val countryName = etCountryName.text.toString().trim()

            // Скрываем клавиатуру при нажатии на кнопку
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(it.windowToken, 0)

            // Проверка на пустое поле
            if (countryName.isEmpty()) {
                etCountryName.error = "Введите название страны"
                return@setOnClickListener
            }
            performSearch(countryName)
        }
    }

    private fun performSearch(countryName: String) {
        lifecycleScope.launch {
            progressBar.visibility = View.VISIBLE
            tvStatus.text = "Загрузка..."
            tvResult.text = ""

            try {
                val response = RetrofitClient.api.getCountryByName(countryName)

                if (response.isSuccessful) {
                    val jsonElement = response.body()

                    if (jsonElement != null && jsonElement.isJsonArray) {
                        val listType = object : TypeToken<List<Country>>() {}.type
                        val countries: List<Country> = Gson().fromJson(jsonElement, listType)

                        if (countries.isEmpty()) {
                            tvStatus.text = "Код ответа: ${response.code()} ${response.message()}"
                            tvResult.text = "Страна не найдена (пустой ответ)"
                        } else {
                            val country = countries.first()

                            val capital = country.capital
                            val population = country.population?.let { formatPopulation(it) } ?: "—"
                            val region = country.region ?: "—"
                            // 👈 Берем просто name, так как это строка
                            val commonName = country.name ?: countryName

                            tvStatus.text = "Код ответа: ${response.code()} ${response.message()}"

                            tvResult.text = buildString {
                                appendLine("Страна: $commonName")
                                appendLine("Столица: $capital")
                                appendLine("Население: $population")
                                appendLine("Регион: $region")
                            }
                        }
                    } else {
                        tvStatus.text = "Код ответа: ${response.code()} ${response.message()}"
                        tvResult.text = "Неожиданный формат ответа: $jsonElement"
                    }
                } else {
                    tvStatus.text = "Код ответа: ${response.code()} ${response.message()}"
                    if (response.code() == 404) {
                        tvResult.text = "Страна не найдена. Проверьте название и попробуйте снова."
                    } else {
                        tvResult.text = "Ошибка HTTP: ${response.code()}"
                    }
                }
            } catch (e: IOException) {
                tvStatus.text = "Ошибка сети"
                tvResult.text = "Не удалось выполнить запрос: ${e.message ?: "неизвестная ошибка"}"
            } catch (e: Exception) {
                tvStatus.text = "Ошибка"
                tvResult.text = "Произошла ошибка: ${e.message ?: "неизвестная ошибка"}"
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }

    // Форматирование населения (например, 83240525 -> 83 240 525)
    private fun formatPopulation(population: Long): String {
        return String.format(Locale.getDefault(), "%,d", population).replace(',', ' ')
    }
}