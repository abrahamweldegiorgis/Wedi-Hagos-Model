package com.example.wedihagosbusinessmodel1.ui.gabyaManagment

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wedihagosbusinessmodel1.ImportantObjects.RETURNED_GABYA
import com.example.wedihagosbusinessmodel1.ImportantObjects.UNRETURNED_GABYA
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.data.Graph
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Sells
import com.example.wedihagosbusinessmodel1.data.repository.SellsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.util.concurrent.ConcurrentHashMap

private val locks = ConcurrentHashMap<Int, Mutex>()

class GabyaViewModel(
    private val sellsRepository: SellsRepository = Graph.sellRepository
) : ViewModel() {


    val allSells: StateFlow<List<Sells>> = sellsRepository
        .getAllSells
        .map { sells ->
            sells
                .filterNot { it.pureKg == it.kg }
                .sortedByDescending { it.date }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // 1) Track which sellIds are updating
    private val _updatingSellIds = MutableStateFlow<Set<Int>>(emptySet())
    val updatingSellIds: StateFlow<Set<Int>> = _updatingSellIds

    fun updateSellsGabyNumberList(sell: Sells, newGabyaNumberStatus: List<Pair<String, Boolean>>) {
        val mux = locks.getOrPut(sell.sellId) { Mutex() }
        val snapshot = newGabyaNumberStatus.toList()
        viewModelScope.launch(Dispatchers.IO) {
            _updatingSellIds.update { it + sell.sellId }
            try {
                mux.withLock {
                    sellsRepository.updateSell(sell.copy(gabyaNumberAndIsCompleted = snapshot))
                }
            }finally {
                delay(700)
                _updatingSellIds.update { it - sell.sellId }
            }
        }
    }


    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _searchCategory = MutableStateFlow(GabyaFilterCategory.GabyaNumber) // Default category
    val searchCategory: StateFlow<GabyaFilterCategory> = _searchCategory

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSearchCategory(category: GabyaFilterCategory) {
        _searchCategory.value = category
    }

    fun resetSearch() {
        _searchQuery.value = ""
        _searchCategory.value = GabyaFilterCategory.GabyaNumber  // Reset to default category
    }


    @OptIn(FlowPreview::class)
    val filteredGabyaSells: StateFlow<List<Sells>> = combine(
        allSells ,
        searchQuery,
            searchCategory
        ) { sells, query, category ->

        if (query.isBlank()) return@combine sells

        sells.filter { sells ->
            val day = sells.date.dayOfMonth
            val month = sells.date.monthValue
            val year = sells.date.year

            // Compact key for the date
            val digitKey = "%02d%02d%04d".format(day, month, year)

            when (category) {
                GabyaFilterCategory.CustomerName -> sells.customerName.contains(query, ignoreCase = true)

                GabyaFilterCategory.SellDate -> {
                    // Remove ONLY '/', '-', '.' and whitespace
                    val qDigits = query.trim().replace(Regex("[/.\\-\\s]"), "")
                    // Partial match is preserved via contains on the compact key
                    qDigits.isNotEmpty() && digitKey.contains(qDigits)
                }
                GabyaFilterCategory.ThijaGabya -> sells.thijaBabya.toString().contains(query, ignoreCase = true) // Assuming there's a 'status' property
                GabyaFilterCategory.GabyaNumber -> sells.gabyaNumberAndIsCompleted.any { it.first.contains(query, ignoreCase = true) }
                GabyaFilterCategory.GabyaIsCompleted -> {
                    when (query.trim().lowercase()) {
                        RETURNED_GABYA -> sells.gabyaNumberAndIsCompleted.any { it.second }
                        UNRETURNED_GABYA -> sells.gabyaNumberAndIsCompleted.any { !it.second }
                        else -> true // treat empty/unknown as no filter
                    }
                }
            }
        }
    }
//        .debounce(300) // Debounce for performance
        .flowOn(Dispatchers.Default) // shift heavy work off main
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())


    val latestRepeatedGabyasWithDate: StateFlow<List<Pair<String, LocalDate>>> = allSells
        .map { sells ->
            sells
                .flatMap { sell -> sell.gabyaNumberAndIsCompleted.map { it.first to sell.date } }        // Pair of gabya number and date
                .groupBy { it.first }                                                                    // group by gabya number
                .filterValues { it.size > 1 }                                                            // keep only repeated gabyas
                .mapNotNull { (_, values) -> values.maxByOrNull { it.second } }                          // pick the latest date from each group
        }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())



    val flaggedGabyas: StateFlow<List<FlaggedGabya>> = combine(
        allSells,
        latestRepeatedGabyasWithDate
    ) { sells, latestPairs ->
        // Fast lookup for latest pairs
        val latestSet = latestPairs.toSet()

        sells.flatMap { sell ->
            sell.gabyaNumberAndIsCompleted.asSequence()
                .filter { pair ->
                    val number = pair.first
                    val completed = pair.second
                    val isRepeated = latestPairs.any { it.first == number }
                    val isNotLatest = (number to sell.date) !in latestSet
                    isRepeated && isNotLatest && !completed
                }
                .map { pair ->
                    FlaggedGabya(
                        number = pair.first,
                        date = sell.date,
                        id = sell.sellId,
                        customerName = sell.customerName,
                    )
                }
                .toList()
        }
    }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Group by gabya number for the dialog display
    val flaggedGabyasGrouped: StateFlow<Map<String, List<FlaggedGabya>>> = flaggedGabyas
        .map { list ->
            list
                .groupBy { it.number }
                .mapValues { (_, v) -> v.sortedByDescending { it.date } }
        }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

}


enum class GabyaFilterCategory(@StringRes val labelRes: Int, val widthDp: Int) {
    CustomerName(R.string.customer_name_header, 160),
    SellDate(R.string.sells_date_header, 160),
    ThijaGabya(R.string.thija_gabya_header, 160),
    GabyaNumber(R.string.gabya_no_header, 160),
    GabyaIsCompleted(R.string.is_completed, 160)
}

enum class ProductColor(
    @StringRes val nameRes: Int,
    val color: Color
) {
    Orange(R.string.orange, Color(0xFFFF9800)),        // ኣራንሺ
    Tomato(R.string.tomato, Color(0xFFE53935)),        // ኮሚደረ
    Pepper(R.string.pepper, Color(0xFF388E3C)),        // ጉዕ
    Papaya(R.string.papaya, Color(0xFFFFB74D)),        // ፓፓዮ
    Guava(R.string.guava, Color(0xFF4CAF50)),          // ዘይትቡን
    Mango(R.string.mango, Color(0xFFFFC107)),          // ማንጉስ
    Lemon(R.string.lemon, Color(0xFFFFFF8D)),          // ለሚን
    Onion(R.string.onion, Color(0xFF6D4C41)),          // ሽጉርቲ
    Potato(R.string.potato, Color(0xFFA1887F)),        // ድንሽ
    Mandarin(R.string.mandarin, Color(0xFFFFA726)),    // ማንዳሪን
    Pepperoni(R.string.pepperoni, Color(0xFFD32F2F)),  // ፐፐሮኒ
    Zucchini(R.string.zucchini, Color(0xFF8BC34A)),    // ዙኪኒ
    Carrot(R.string.carrot, Color(0xFFFF7043)),        // ካሮት
    Kawlo(R.string.kawlo, Color(0xFF9CCC65)),          // ካውሎ
    Duba(R.string.duba, Color(0xFFFF8A65)),            // ዱባ
    Salad(R.string.salad, Color(0xFF4DB6AC)),          // ሳላጣ
    WhiteOnion(R.string.white_onion, Color(0xFFE0E0E0)), // ጻዕዳ ሽጉርቲ
    RedRoot(R.string.red_root, Color(0xFFB71C1C)),     // ቐይሕ ሱር
    Vegetable(R.string.vegetable, Color(0xFF43A047)),  // ኣሕምልቲ
    Apple(R.string.apple, Color(0xFF66BB6A)),          // ቱፋሕ
    Ananias(R.string.ananias, Color(0xFFFFEB3B)),      // ኣናንያስ
    Birchiq(R.string.birchiq, Color(0xFFDCE775)),      // ብርቺቕ
    Jirjir(R.string.jirjir, Color(0xFF1B5E20)),        // ጅርጅር
    Bamia(R.string.bamia, Color(0xFF009688)),          // ባሚያ
    Banana(R.string.banana, Color(0xFFFFF176));        // ባናና

    companion object {
        fun fromName(context: Context, productName: String): ProductColor? {
            return entries.firstOrNull { context.getString(it.nameRes) == productName }
        }
    }
}

// Optional: include extra fields you want to show in the dialog
data class FlaggedGabya(
    val number: String,
    val date: LocalDate,
    val id: Int,
    val customerName: String,
)