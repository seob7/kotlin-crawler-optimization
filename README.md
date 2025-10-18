# 🚀 Jsoup Blocking I/O 성능 개선

## ❌ 문제 - Jsoup의 Blocking I/O 동작
### 🧱 기존 Blocking 방식 코드

```
class BlockingCrawler {

    suspend fun crawlNoticeSummaries(): List<Notice> = coroutineScope {
        val pageUrl = "https://-------------------------------"
        val document = Jsoup.connect(pageUrl).get()
        val rows = document.select("table.basic_table tbody tr")
	    .
        .
        .
	}
}
```

`Jsoup.connect().get()` 메서드는 **Blocking I/O** 호출   
만약 150개의 요청을 보낸다면, 이론적으로 150개의 스레드가 아무것도 하지 못하고 응답을 기다리는 상황에 빠짐
➝ 비효율

### ✅ 개선된 코드
```
class NonBlockingCrawler {

    private val httpClient = HttpClient(CIO)

    suspend fun crawlNoticeSummaries(): List<Notice> = coroutineScope {
        val pageUrl = "https://www.ut.ac.kr/cop/bbs/BBSMSTR_000000000059/selectBoardList.do"
        val html: String = httpClient.get(pageUrl).body()
        val document = withContext(Dispatchers.Default) {
            Jsoup.parse(html)
        }

        val rows = document.select("table.basic_table tbody tr")
		.
        .
        .
	}
}
```

**Ktor HttpClient를 이용한 Non-Blocking 전환**   
네트워크 통신 부분을 `Ktor` 로 대체하고, HTML 파싱만 `Jsoup` 이 담당하도록 분리

## 📈 성능 개선 결과
| 방식 | 총 소요 시간 | 사용된 스레드 수 |
|----|----|----|
| Blocking(Jsoup) | 6876ms | 414개 |
| Non-Blocking(Ktor) | 6981ms | 71개 |

소요 시간에는 별로 차이가 없지만, 사용한 스레드 수가 414개에서 71개로, **약 83% 감소**했습니다.