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


class OptionsViewModel: ViewModel() {
    private val _options = MutableLiveData<List<OptionDto>>()
    val options: LiveData<List<OptionDto>> = _options

    fun load(categoryId: Int) {
        Log.d("OPTIONS_VM", "load() pozvan, categoryId=$categoryId")

        viewModelScope.launch {
            try {
                val data = RetrofitInstance.api.getOptionsByCategory(categoryId)

                Log.d("OPTIONS_VM", "API vratio ${data.size} itema")
                data.forEach {
                    Log.d("OPTIONS_VM", "Item: id=${it.id}, name=${it.name}, image=${it.imageUrl}")
                }

                _options.postValue(data)

            } catch (e: Exception) {
                Log.e("OPTIONS_VM", "GRESKA PRI POZIVU API-ja", e)
            }
        }
    }
}