package com.fx

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlin.system.measureTimeMillis

/**
 * 150번 Http 요청
 * Blocking : 414개 쓰레드 사용
 * Non-Blocking : 71개 쓰레드 사용
 * 약 83% 쓰레드 감소
 */
fun main() {
    val blockingCrawler = BlockingCrawler()
    val nonBlockingCrawler = NonBlockingCrawler()

    val initialThreadCount = Thread.activeCount()
    println("테스트 시작 전 스레드 수: $initialThreadCount")

    val totalExecutionTime = measureTimeMillis {
        runBlocking {
            val jobs = List(150) {
                async(Dispatchers.IO) {
//                    blockingCrawler.crawlNoticeSummaries()
                    nonBlockingCrawler.crawlNoticeSummaries()
                }
            }
            jobs.forEach { it.await() }
        }
    }

    val finalThreadCount = Thread.activeCount()
    println("테스트 종료 후 스레드 수: $finalThreadCount")

    println("=========================================")
    println("총 소요 시간: ${totalExecutionTime}ms")
    println("총 사용 스레드 수: ${finalThreadCount - initialThreadCount }")
    println("=========================================")

}