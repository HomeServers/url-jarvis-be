package io.hunknownn.urljarvis.application.port.out.persistence

import io.hunknownn.urljarvis.domain.search.SearchResult
import io.hunknownn.urljarvis.domain.url.UrlChunk

/**
 * URL 청크 + 벡터 저장/검색 Output Port.
 * 벡터 유사도 + 키워드 매칭을 RRF로 결합한 하이브리드 검색을 수행한다.
 */
interface UrlChunkRepository {
    fun saveAll(chunks: List<UrlChunk>)

    /** URL의 모든 청크 삭제 (URL 삭제 시) */
    fun deleteByUrlId(urlId: Long)

    /** 크롤링 본문 청크만 삭제 (재크롤링 시 사용자 메모 청크는 보존) */
    fun deleteContentChunksByUrlId(urlId: Long)

    /** 메모 청크를 저장하거나 갱신 (URL당 1건) */
    fun upsertMemoChunk(urlId: Long, content: String, embedding: FloatArray)

    fun deleteMemoChunk(urlId: Long)

    /**
     * 사용자의 전체 URL을 대상으로 하이브리드 검색.
     * [urlIdFilter]가 주어지면 해당 URL들로만 대상을 한정한다 (태그 필터링).
     */
    fun searchByUserId(
        userId: Long,
        queryEmbedding: FloatArray,
        query: String,
        topK: Int,
        urlIdFilter: Collection<Long>? = null
    ): List<SearchResult>

    /** 특정 URL 내에서 하이브리드 검색 */
    fun searchByUrlId(urlId: Long, queryEmbedding: FloatArray, query: String, topK: Int): List<SearchResult>
}
