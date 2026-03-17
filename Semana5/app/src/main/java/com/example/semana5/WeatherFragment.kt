package com.example.semana5

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.semana5.api.WeatherResponse
import com.example.semana5.api.WeatherService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class WeatherFragment : Fragment() {

    private lateinit var editCity: EditText
    private lateinit var btnSearch: Button
    private lateinit var txtResult: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_weather, container, false)

        editCity = view.findViewById(R.id.editCity)
        btnSearch = view.findViewById(R.id.btnSearch)
        txtResult = view.findViewById(R.id.txtResult)

        btnSearch.setOnClickListener {
            val city = editCity.text.toString()
            if (city.isNotEmpty()) {
                fetchWeather(city)
            } else {
                Toast.makeText(context, "Por favor, digite uma cidade", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }

    private fun fetchWeather(city: String) {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/data/2.5/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val service = retrofit.create(WeatherService::class.java)
        val apiKey = "YOUR_API_KEY" // O usuário deve inserir sua própria chave

        service.getWeather(city, apiKey, "metric").enqueue(object : Callback<WeatherResponse> {
            override fun onResponse(call: Call<WeatherResponse>, response: Response<WeatherResponse>) {
                if (response.isSuccessful) {
                    val weather = response.body()
                    txtResult.text = "Cidade: ${weather?.name}\nTemperatura: ${weather?.main?.temp}°C"
                } else {
                    txtResult.text = "Erro ao buscar clima"
                }
            }

            override fun onFailure(call: Call<WeatherResponse>, t: Throwable) {
                txtResult.text = "Falha na conexão: ${t.message}"
            }
        })
    }
}