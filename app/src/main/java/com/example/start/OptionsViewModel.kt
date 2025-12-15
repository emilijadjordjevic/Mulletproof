package com.example.start
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import android.util.Log


class OptionsViewModel : ViewModel() {

    private val _options = MutableLiveData<List<OptionDto>>()
    val options: LiveData<List<OptionDto>> = _options

    fun load(categoryId: Int) {
        viewModelScope.launch {
            try {
                Log.d("OPTIONS_VM", "Poziv API za categoryId=$categoryId")

                val data = RetrofitInstance.api.getOptionsByCategory(categoryId)

                Log.d("OPTIONS_VM", "API VRATIO: ${data.size} podataka")
                Log.d("OPTIONS_VM", data.toString())

                _options.postValue(data)
            } catch (e: Exception) {
                Log.e("OPTIONS_VM", "API ERROR", e)
            }
        }
    }
}
