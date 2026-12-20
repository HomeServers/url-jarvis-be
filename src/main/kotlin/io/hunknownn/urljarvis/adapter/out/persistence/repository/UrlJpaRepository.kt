package io.hunknownn.urljarvis.adapter.out.persistence.repository

import io.hunknownn.urljarvis.adapter.out.persistence.entity.UrlJpaEntity
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query

interface UrlJpaRepository : JpaRepository<UrlJpaEntity, Long> {
    fun findByUserId(userId: Long, pageable: Pageable): Page<UrlJpaEntity>
    fun findByIdAndUserId(id: Long, userId: Long): UrlJpaEntity?
    fun findByUserIdAndUrl(userId: Long, url: String): UrlJpaEntity?

    /**
     * 주어진 태그를 *모두* 가진 URL만 조회 (AND 조건).
     * 정렬은 SQL에 고정되어 있으므로 Pageable의 Sort는 전달하지 않는다.
     */
    @Query(
        value = """
            SELECT u.* FROM urls u
            WHERE u.user_id = :userId
              AND (
                SELECT COUNT(DISTINCT t.id)
                FROM url_tags ut JOIN tags t ON t.id = ut.tag_id
                WHERE ut.url_id = u.id AND t.user_id = :userId AND t.name IN (:tagNames)
              ) = :tagCount
            ORDER BY u.created_at DESC, u.id DESC
        """,
        countQuery = """
            SELECT COUNT(*) FROM urls u
            WHERE u.user_id = :userId
              AND (
                SELECT COUNT(DISTINCT t.id)
                FROM url_tags ut JOIN tags t ON t.id = ut.tag_id
                WHERE ut.url_id = u.id AND t.user_id = :userId AND t.name IN (:tagNames)
              ) = :tagCount
        """,
        nativeQuery = true
    )
    fun findByUserIdAndAllTagNames(
        userId: Long,
        tagNames: Collection<String>,
        tagCount: Long,
        pageable: Pageable
    ): Page<UrlJpaEntity>

    @Modifying
    @Query("UPDATE UrlJpaEntity u SET u.status = :status, u.failReason = :failReason, u.updatedAt = CURRENT_TIMESTAMP WHERE u.id = :id")
    fun updateStatus(id: Long, status: io.hunknownn.urljarvis.domain.url.CrawlStatus, failReason: String? = null)

    @Modifying
    @Query("UPDATE UrlJpaEntity u SET u.memo = :memo, u.updatedAt = CURRENT_TIMESTAMP WHERE u.id = :id")
    fun updateMemo(id: Long, memo: String?)
}
