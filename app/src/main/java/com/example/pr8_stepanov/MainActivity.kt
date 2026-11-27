package com.example.pr8_stepanov

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.io.IOException
class MainActivity : AppCompatActivity() {
    private lateinit var etCountryName: EditText
    private lateinit var btnSearch: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvStatus: TextView
    private lateinit var tvResult: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etCountryName = findViewById(R.id.etCountryName)
        btnSearch = findViewById(R.id.btnSearch)
        progressBar = findViewById(R.id.progressBar)
        tvStatus = findViewById(R.id.tvStatus)
        tvResult = findViewById(R.id.tvResult)

        btnSearch.setOnClickListener {
            val countryName = etCountryName.text.toString().trim()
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
                    val countries = response.body()

                    if (countries.isNullOrEmpty()) {
                        tvStatus.text = "Код ответа: ${response.code()} ${response.message()}"
                        tvResult.text = "Страна не найдена (пустой ответ)"
                    } else {
                        val country = countries.first()

                        val capital = country.capital?.joinToString(", ") ?: "—"
                        val population = country.population?.let { formatPopulation(it) } ?: "—"
                        val region = country.region ?: "—"
                        val commonName = country.name?.common ?: countryName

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
    private fun formatPopulation(population: Long): String {
        return "%,d".format(population).replace(',', ' ')
    }
}