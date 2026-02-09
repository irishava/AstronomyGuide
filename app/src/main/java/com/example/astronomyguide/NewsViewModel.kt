package com.example.astronomyguide

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.*
import kotlin.random.Random

data class NewsItem(
    val id: Int,
    val title: String,
    val content: String,
    var likes: Int = 0
)

class NewsViewModel : ViewModel() {
    private val allNews = listOf(
        NewsItem(1, "Открытие новой планеты", "Ученые обнаружили экзопланету в созвездии Лиры, которая может быть пригодна для жизни"),
        NewsItem(2, "Лунное затмение", "Завтра вечером можно будет наблюдать полное лунное затмение, которое продлится 3 часа"),
        NewsItem(3, "Марсоход Perseverance", "Новые образцы грунта с Марса показывают наличие воды в прошлом планеты"),
        NewsItem(4, "Спутник James Webb", "Телескоп сделал снимки самых далеких галактик, возраст которых 13 млрд лет"),
        NewsItem(5, "Солнечная активность", "На Солнце зафиксирована мощная вспышка класса X, которая может вызвать магнитные бури"),
        NewsItem(6, "Астероид приближается", "Астероид 2024-GT диаметром 50 метров пролетит рядом с Землей на расстоянии 1 млн км"),
        NewsItem(7, "Черная дыра", "Астрономы обнаружили самую большую черную дыру массой в 30 млрд солнц"),
        NewsItem(8, "МКС расширяется", "К Международной космической станции присоединили новый исследовательский модуль"),
        NewsItem(9, "Галактика Андромеды", "Новые исследования нашей соседней галактики показали неожиданную скорость вращения"),
        NewsItem(10, "Космический туризм", "Первая частная экспедиция к Луне запланирована на 2025 год, билет стоит $150 млн")
    )

    var displayedNews by mutableStateOf(allNews.shuffled().take(4))
        private set

    private var updateJob: Job? = null

    init {
        startNewsRotation()
    }

    private fun startNewsRotation() {
        updateJob = CoroutineScope(Dispatchers.Main).launch {
            while (isActive) {
                delay(5000L) // 5 секунд
                updateRandomNews()
            }
        }
    }

    private fun updateRandomNews() {
        val currentNewsIds = displayedNews.map { it.id }
        val availableNews = allNews.filter { it.id !in currentNewsIds }

        if (availableNews.isNotEmpty()) {
            val randomNews = availableNews.random()
            val randomPosition = Random.nextInt(4)

            displayedNews = displayedNews.toMutableList().apply {
                this[randomPosition] = randomNews.copy(likes = 0)
            }
        } else {
            // Если все новости уже показаны, перемешиваем заново
            displayedNews = allNews.shuffled().take(4).map { it.copy(likes = 0) }
        }
    }

    fun likeNews(newsId: Int) {
        displayedNews = displayedNews.map { news ->
            if (news.id == newsId) {
                news.copy(likes = news.likes + 1)
            } else {
                news
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        updateJob?.cancel()
    }
}