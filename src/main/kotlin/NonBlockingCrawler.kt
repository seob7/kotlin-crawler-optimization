package com.fx

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.request.get
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class NonBlockingCrawler {

    private val httpClient = HttpClient(CIO)

    suspend fun crawlNoticeSummaries(): List<Notice> = coroutineScope {
        val pageUrl = "https://www.ut.ac.kr/cop/bbs/BBSMSTR_000000000059/selectBoardList.do"
        val html: String = httpClient.get(pageUrl).body()
        val document = withContext(Dispatchers.Default) {
            Jsoup.parse(html)
        }

        val rows = document.select("table.basic_table tbody tr")

        val deferredList = rows.map { row ->
            async(Dispatchers.Default) {
                try {
                    val linkElement = row.selectFirst("td.left a") // [공지]
                    val formElement = row.selectFirst("td.left form") // 일반글

                    val (nttId, contentUrl, title) = when {
                        linkElement != null -> {
                            val pathUrl = linkElement.attr("href").trim()
                            val nttId =
                                pathUrl.substringAfter("nttId=").substringBefore("&").toLongOrNull()
                                    ?: 0L
                            Triple(
                                nttId,
                                "https://www.ut.ac.kr" + pathUrl,
                                linkElement.text().trim()
                            )
                        }

                        formElement != null -> {
                            val actionUrl = formElement.attr("action").trim()
                            val nttId = formElement.selectFirst("input[name=nttId]")?.attr("value")
                                ?.toLongOrNull() ?: 0L
                            val titleText =
                                formElement.selectFirst("input[type=submit]")?.attr("value")?.trim()
                                    .orEmpty()
                            Triple(
                                nttId,
                                "https://www.ut.ac.kr" + actionUrl + "?nttId=$nttId",
                                titleText
                            )
                        }

                        else -> return@async null
                    }

                    if (nttId == 0L || title.isBlank()) return@async null

                    val department = row.selectFirst("td.problem_name")?.text()?.trim().orEmpty()

                    val registrationDateStr = row.select("td.date").first()?.text()?.trim()
                    val registrationDate = registrationDateStr?.let {
                        LocalDate.parse(it, DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                    } ?: LocalDate.now()

                    val isAttachment = row.select("td.problem_file a").isNotEmpty()

                    Notice(
                        nttId = nttId,
                        title = title,
                        department = department,
                        contentUrl = contentUrl,
                        contentImageUrl = null, // 상세에서 채움
                        registrationDate = registrationDate,
                        isAttachment = isAttachment,
//                        topic = topic,
                        createdAt = LocalDateTime.now()
                    )
                } catch (e: Exception) {
                    println("crawlNoticeSummaries error: ${e.message}")
                    null
                }
            }
        }

        deferredList.awaitAll().filterNotNull()
    }
}